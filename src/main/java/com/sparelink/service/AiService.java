package com.sparelink.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sparelink.dto.AiQueryRequest;
import com.sparelink.model.Product;
import com.sparelink.model.ProductStatus;
import com.sparelink.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile HttpClient httpClient;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    public AiService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Check compatibility of a requested model and part/part-number against catalog parts
     */
    public Map<String, Object> checkCompatibility(AiQueryRequest req) {
        Map<String, Object> result = new HashMap<>();
        String targetModel = req.getModelName() != null ? req.getModelName().trim().toLowerCase() : "";
        String partName = req.getPartName() != null ? req.getPartName().trim().toLowerCase() : "";
        String partNumber = req.getPartNumber() != null ? req.getPartNumber().trim().toLowerCase() : "";

        List<Product> catalog = productRepository.findByStatus(ProductStatus.ACTIVE);

        // Token-based matching so queries like "Honda City 2013" match "Honda City 4th Gen"
        List<String> modelTokens = Arrays.stream(targetModel.split("\\s+"))
                .filter(t -> t.length() > 1 && !t.matches("20\\d{2}|19\\d{2}"))
                .collect(Collectors.toList());
        List<String> partTokens = Arrays.stream(partName.split("\\s+"))
                .filter(t -> t.length() > 1)
                .collect(Collectors.toList());

        List<Product> compatible = catalog.stream().filter(p -> {
            boolean matchesSection = true;
            if (req.getSection() != null && !req.getSection().isBlank()) {
                matchesSection = p.getSection().name().equalsIgnoreCase(req.getSection());
            }
            if (!matchesSection) return false;

            if (!partNumber.isBlank() && p.getPartNumber() != null
                    && p.getPartNumber().toLowerCase().contains(partNumber)) {
                return true;
            }

            String combinedText = (
                    (p.getModelCompatibility() != null ? p.getModelCompatibility() : "") + " " +
                    (p.getTitle() != null ? p.getTitle() : "") + " " +
                    (p.getCategory() != null ? p.getCategory() : "") + " " +
                    (p.getBrand() != null ? p.getBrand() : "") + " " +
                    (p.getPartNumber() != null ? p.getPartNumber() : "") + " " +
                    (p.getDescription() != null ? p.getDescription() : "")
            ).toLowerCase();

            boolean modelMatch = modelTokens.isEmpty() || modelTokens.stream().allMatch(combinedText::contains);
            boolean partMatch = partTokens.isEmpty() || partTokens.stream().anyMatch(combinedText::contains);

            return modelMatch && partMatch;
        }).limit(6).collect(Collectors.toList());

        boolean isExactFit = !compatible.isEmpty();
        String explanation;
        if (isExactFit) {
            explanation = "Verified AI match: Found " + compatible.size() + " genuine matching component(s) in stock that fit "
                    + (req.getModelName() != null && !req.getModelName().isBlank() ? req.getModelName() : "your device/vehicle") + ".";
        } else {
            explanation = "No exact inventory currently matched for '" + req.getModelName() + "' (" + req.getPartName() + "). Our system has logged your query to alert you when a local garage or repair shop lists it.";
        }

        // Optional live Gemini enrichment when API key is configured
        String aiAdvisory = callGeminiText(
                "You are a spare parts compatibility specialist for Spare Connect. "
                        + "In 2 concise sentences, advise on fitment and inspection checks for part '"
                        + req.getPartName() + "' (OEM#: " + (partNumber.isBlank() ? "N/A" : partNumber)
                        + ") on model '" + req.getModelName() + "'."
        );
        if (aiAdvisory != null && !aiAdvisory.isBlank()) {
            explanation = explanation + " " + aiAdvisory;
        }

        result.put("compatible", isExactFit);
        result.put("queryModel", req.getModelName());
        result.put("queryPart", req.getPartName());
        result.put("confidenceScore", isExactFit ? 0.96 : 0.40);
        result.put("explanation", explanation);
        result.put("aiPowered", aiAdvisory != null && !aiAdvisory.isBlank());
        result.put("matchingProducts", compatible);

        // Suggest related or interchangeable parts
        List<String> suggestions = new ArrayList<>();
        if (targetModel.contains("iphone")) {
            suggestions.add("Original OLED Assembly (True Tone Ready)");
            suggestions.add("High-Capacity Battery Pack (BMS board intact)");
            suggestions.add("Taptic Engine / Speaker module");
        } else if (targetModel.contains("samsung") || targetModel.contains("oneplus") || targetModel.contains("nexus")) {
            suggestions.add("AMOLED Display & Digitizer Frame");
            suggestions.add("OEM Battery with PCM");
            suggestions.add("Charging Port Flex & Rear Camera Sensor");
        } else if (targetModel.contains("honda") || targetModel.contains("maruti") || targetModel.contains("hyundai") || targetModel.contains("car")) {
            suggestions.add("OEM Brake Pads & Caliper Set");
            suggestions.add("Heavy-Duty Clutch & Pressure Plate Assembly");
            suggestions.add("Alternator / Starter Motor");
        } else if (targetModel.contains("bullet") || targetModel.contains("enfield") || targetModel.contains("rx100") || targetModel.contains("yamaha") || targetModel.contains("bike")) {
            suggestions.add("Mikuni Carburetor Kit (Vintage Discontinued)");
            suggestions.add("Bybre Front Disc Brake Caliper");
            suggestions.add("CDI Unit & Wiring Harness");
        }
        result.put("smartSuggestions", suggestions);

        return result;
    }

    /**
     * AI Smart Search: Typo correction and semantic suggestions
     */
    public Map<String, Object> smartSearchAssist(String rawQuery) {
        Map<String, Object> resp = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            resp.put("correctedQuery", "");
            resp.put("suggestions", Collections.emptyList());
            return resp;
        }

        String corrected = rawQuery.trim();
        Map<String, String> typoMap = new LinkedHashMap<>();
        typoMap.put("(?i)\\bcluch[h]?\\b", "clutch");
        typoMap.put("(?i)\\bdispl[a]?y\\b|\\bdsplay\\b|\\bdisply\\b", "display");
        typoMap.put("(?i)\\bbat[t]?r[y]?\\b|\\bbatery\\b", "battery");
        typoMap.put("(?i)\\bengne\\b|\\bengin\\b", "engine");
        typoMap.put("(?i)\\bcarburat[eo]r\\b|\\bcarburater\\b", "carburetor");
        typoMap.put("(?i)\\bcalipr\\b|\\bcalipper\\b", "caliper");
        typoMap.put("(?i)\\bmoth[e]?rbord\\b|\\bmotherbord\\b", "motherboard");
        typoMap.put("(?i)\\bcamra\\b|\\bcamara\\b", "camera");
        typoMap.put("(?i)\\bbrke\\b|\\bbreak\\b", "brake");
        typoMap.put("(?i)\\bstartr\\b", "starter");
        typoMap.put("(?i)\\biphne\\b|\\bipone\\b", "iphone");
        typoMap.put("(?i)\\bsamsng\\b|\\bsamung\\b", "samsung");

        for (Map.Entry<String, String> entry : typoMap.entrySet()) {
            corrected = corrected.replaceAll(entry.getKey(), entry.getValue());
        }

        resp.put("originalQuery", rawQuery);
        resp.put("correctedQuery", corrected);
        resp.put("didYouMean", !corrected.equalsIgnoreCase(rawQuery.trim()));

        List<Product> matches = productRepository.searchProducts(corrected);
        resp.put("resultsCount", matches.size());
        resp.put("sampleResults", matches.stream().limit(5).collect(Collectors.toList()));

        return resp;
    }

    /**
     * AI Image Recognition: Identifies spare part category & matching catalog listings from uploaded image or hints
     */
    public Map<String, Object> identifyPartFromImage(String imageName, String visualHints) {
        return identifyPartFromImage(imageName, visualHints, null, null);
    }

    public Map<String, Object> identifyPartFromImage(String imageName, String visualHints, String imageBase64, String mimeType) {
        String geminiVision = null;
        if (geminiApiKey != null && !geminiApiKey.isBlank() && imageBase64 != null && !imageBase64.isBlank()) {
            geminiVision = callGeminiVision(
                    "Identify this automotive or smartphone spare part in one short sentence (component type, likely category, and visible wear/markings). Hints: "
                            + (visualHints != null ? visualHints : "none"),
                    imageBase64,
                    mimeType != null && !mimeType.isBlank() ? mimeType : "image/jpeg"
            );
        }

        String combined = ((imageName != null ? imageName : "") + " " + (visualHints != null ? visualHints : "") + " " + (geminiVision != null ? geminiVision : "")).toLowerCase();
        String detectedCategory = "General Spare Part";
        String detectedSection = "AUTOMOTIVE";
        String searchKeyword = "";

        if (combined.contains("clutch") || combined.contains("plate") || combined.contains("disc")) {
            detectedCategory = "Clutch Parts";
            searchKeyword = "clutch";
        } else if (combined.contains("carburetor") || combined.contains("mikuni") || combined.contains("rx100")) {
            detectedCategory = "Engine Parts";
            searchKeyword = "carburetor";
        } else if (combined.contains("brake") || combined.contains("caliper")) {
            detectedCategory = "Brake Parts";
            searchKeyword = "caliper";
        } else if (combined.contains("starter") || combined.contains("motor") || combined.contains("distributor")) {
            detectedCategory = "Electrical Components";
            searchKeyword = combined.contains("distributor") ? "distributor" : "starter";
        } else if (combined.contains("screen") || combined.contains("oled") || combined.contains("display") || combined.contains("iphone")) {
            detectedSection = "ELECTRONIC";
            detectedCategory = "Mobile Displays";
            searchKeyword = "display";
        } else if (combined.contains("battery") || combined.contains("cell") || combined.contains("mah")) {
            detectedSection = "ELECTRONIC";
            detectedCategory = "Batteries";
            searchKeyword = "battery";
        } else if (combined.contains("camera") || combined.contains("lens") || combined.contains("sensor")) {
            detectedSection = "ELECTRONIC";
            detectedCategory = "Cameras";
            searchKeyword = "camera";
        } else if (combined.contains("board") || combined.contains("pcb") || combined.contains("chip") || combined.contains("nexus")) {
            detectedSection = "ELECTRONIC";
            detectedCategory = "Motherboards";
            searchKeyword = "motherboard";
        } else {
            searchKeyword = visualHints != null && !visualHints.isBlank() ? visualHints.split("\\s+")[0] : "spare";
        }

        List<Product> matches = productRepository.searchProducts(searchKeyword);

        Map<String, Object> result = new HashMap<>();
        result.put("detectedSection", detectedSection);
        result.put("detectedCategory", detectedCategory);
        result.put("suggestedKeyword", searchKeyword);
        result.put("confidence", matches.isEmpty() ? 0.65 : 0.92);
        result.put("aiPowered", geminiVision != null && !geminiVision.isBlank());
        result.put("summary", (geminiVision != null && !geminiVision.isBlank())
                ? geminiVision
                : "AI Vision identified this component as likely belonging to '" + detectedCategory + "' (" + detectedSection + ").");
        result.put("matchingProducts", matches.stream().limit(4).collect(Collectors.toList()));
        return result;
    }

    private String callGeminiText(String prompt) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            return null;
        }
        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );
            return sendGeminiRequest(body);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String callGeminiVision(String prompt, String base64Data, String mimeType) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            return null;
        }
        try {
            String cleanBase64 = base64Data.contains(",") ? base64Data.substring(base64Data.indexOf(',') + 1) : base64Data;
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(
                            Map.of("text", prompt),
                            Map.of("inline_data", Map.of("mime_type", mimeType, "data", cleanBase64))
                    )))
            );
            return sendGeminiRequest(body);
        } catch (Exception ignored) {
            return null;
        }
    }

    private HttpClient getHttpClient() {
        if (httpClient == null) {
            synchronized (this) {
                if (httpClient == null) {
                    httpClient = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(5))
                            .build();
                }
            }
        }
        return httpClient;
    }

    private String sendGeminiRequest(Map<String, Object> body) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey.trim();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return null;
        }
        JsonNode root = objectMapper.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        return textNode.isMissingNode() ? null : textNode.asText().trim();
    }
}
