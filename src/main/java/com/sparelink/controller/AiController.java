package com.sparelink.controller;

import com.sparelink.dto.AiQueryRequest;
import com.sparelink.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/compatibility")
    public ResponseEntity<Map<String, Object>> checkCompatibility(@RequestBody AiQueryRequest req) {
        return ResponseEntity.ok(aiService.checkCompatibility(req));
    }

    @GetMapping("/smart-search")
    public ResponseEntity<Map<String, Object>> smartSearch(@RequestParam String q) {
        return ResponseEntity.ok(aiService.smartSearchAssist(q));
    }

    @PostMapping("/identify-part")
    public ResponseEntity<Map<String, Object>> identifyPart(@RequestBody Map<String, String> payload) {
        String imageName = payload.getOrDefault("imageName", "");
        String hints = payload.getOrDefault("hints", "");
        String imageBase64 = payload.getOrDefault("imageBase64", "");
        String mimeType = payload.getOrDefault("mimeType", "image/jpeg");
        return ResponseEntity.ok(aiService.identifyPartFromImage(imageName, hints, imageBase64, mimeType));
    }
}
