package com.sparelink;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sparelink.model.*;
import com.sparelink.repository.ProductRepository;
import com.sparelink.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SpareConnectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void seedDataAndCatalogFilteringWork() throws Exception {
        mockMvc.perform(get("/api/products").param("section", "AUTOMOTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$[*].section", everyItem(is("AUTOMOTIVE"))));

        mockMvc.perform(get("/api/products")
                        .param("section", "ELECTRONIC")
                        .param("moduleType", "DISCONTINUED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].moduleType", everyItem(is("DISCONTINUED"))));

        // Distance filter around Mumbai should exclude Delhi/Bangalore listings
        mockMvc.perform(get("/api/products")
                        .param("section", "AUTOMOTIVE")
                        .param("userLat", "19.0760")
                        .param("userLng", "72.8777")
                        .param("maxDistanceKm", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].city", everyItem(is("Mumbai"))));
    }

    @Test
    void otpAuthAndShopRegistrationFlow() throws Exception {
        String mobile = "+919000011111";

        mockMvc.perform(post("/api/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mobileNumber", mobile))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Invalid OTP fails
        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mobileNumber", mobile, "otpCode", "000000"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Valid OTP creates/logs in user
        mockMvc.perform(post("/api/auth/verify-otp")
                        .param("role", "GARAGE_OWNER")
                        .param("name", "Test Mechanic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("mobileNumber", mobile, "otpCode", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.role").value("GARAGE_OWNER"));

        // Register shop profile
        mockMvc.perform(post("/api/auth/register-shop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("mobileNumber", mobile),
                                Map.entry("name", "Test Mechanic"),
                                Map.entry("email", "mechanic@example.com"),
                                Map.entry("role", "GARAGE_OWNER"),
                                Map.entry("shopName", "Highway Spares"),
                                Map.entry("sectionType", "AUTOMOTIVE"),
                                Map.entry("address", "Link Road"),
                                Map.entry("city", "Mumbai"),
                                Map.entry("state", "Maharashtra"),
                                Map.entry("pincode", "400053"),
                                Map.entry("latitude", 19.12),
                                Map.entry("longitude", 72.84)
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.shopName").value("Highway Spares"))
                .andExpect(jsonPath("$.user.verificationStatus").value("PENDING"));
    }

    @Test
    void productCreateUpdateViewIncrementAndPriceDropNotification() throws Exception {
        User garage = userRepository.findByMobileNumber("+919820112233").orElseThrow();

        MvcResult createRes = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("title", "Test Alternator Assembly"),
                                Map.entry("section", "AUTOMOTIVE"),
                                Map.entry("moduleType", "SPARE_PART"),
                                Map.entry("category", "Electrical Components"),
                                Map.entry("brand", "Honda"),
                                Map.entry("modelCompatibility", "Honda Jazz 2015"),
                                Map.entry("partNumber", "ALT-991"),
                                Map.entry("condition", "USED_EXCELLENT"),
                                Map.entry("workingStatus", "Bench tested 14.2V"),
                                Map.entry("price", 4500.0),
                                Map.entry("quantity", 1),
                                Map.entry("sellerId", garage.getId())
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        long productId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // Fetching product increments view count
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viewsCount").value(1));

        // Reducing price triggers a PRICE_DROP notification
        mockMvc.perform(put("/api/products/" + productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("price", 3900.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(3900.0));

        mockMvc.perform(get("/api/notifications/user/" + garage.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].type", hasItem("PRICE_DROP")));
    }

    @Test
    void orderPlacementDeductsInventoryAndCancellationRestoresIt() throws Exception {
        User customer = userRepository.findByMobileNumber("+919876543210").orElseThrow();
        User garage = userRepository.findByMobileNumber("+919820112233").orElseThrow();

        Product prod = new Product();
        prod.setTitle("Order Flow Test Brake Rotor");
        prod.setSection(SectionType.AUTOMOTIVE);
        prod.setModuleType(ModuleType.SPARE_PART);
        prod.setCategory("Brake Parts");
        prod.setBrand("Honda");
        prod.setModelCompatibility("Honda Amaze");
        prod.setCondition(ProductCondition.NEW);
        prod.setPrice(2200.0);
        prod.setQuantity(1);
        prod.setSeller(garage);
        prod.setCity("Mumbai");
        prod.setStatus(ProductStatus.ACTIVE);
        prod = productRepository.save(prod);

        // Seller cannot buy own listing
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "customerId", garage.getId(),
                                "productId", prod.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isBadRequest());

        // Customer places order -> stock goes 1 -> 0 and status becomes SOLD_OUT
        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "customerId", customer.getId(),
                                "productId", prod.getId(),
                                "quantity", 1,
                                "deliveryMethod", "STORE_PICKUP",
                                "shippingAddress", "Pickup"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalAmount").value(2200.0))
                .andReturn();

        long orderId = objectMapper.readTree(orderRes.getResponse().getContentAsString()).get("id").asLong();
        Product soldOutProd = productRepository.findById(prod.getId()).orElseThrow();
        assertEquals(0, soldOutProd.getQuantity());
        assertEquals(ProductStatus.SOLD_OUT, soldOutProd.getStatus());

        // Cancelling order restores stock and reactivates listing
        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        Product restoredProd = productRepository.findById(prod.getId()).orElseThrow();
        assertEquals(1, restoredProd.getQuantity());
        assertEquals(ProductStatus.ACTIVE, restoredProd.getStatus());
    }

    @Test
    void inquiryReviewReportAndAdminModerationLifecycle() throws Exception {
        User customer = userRepository.findByMobileNumber("+919876543210").orElseThrow();
        User mobileShop = userRepository.findByMobileNumber("+919702233445").orElseThrow();

        Product prod = new Product();
        prod.setTitle("Moderation Test OLED Screen");
        prod.setSection(SectionType.ELECTRONIC);
        prod.setModuleType(ModuleType.SPARE_PART);
        prod.setCategory("Mobile Displays");
        prod.setBrand("Apple");
        prod.setModelCompatibility("iPhone 12");
        prod.setCondition(ProductCondition.USED_EXCELLENT);
        prod.setPrice(5000.0);
        prod.setQuantity(2);
        prod.setSeller(mobileShop);
        prod.setCity("Mumbai");
        prod.setStatus(ProductStatus.ACTIVE);
        prod = productRepository.save(prod);

        // 1. Inquiry
        mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", prod.getId(),
                                "senderId", customer.getId(),
                                "recipientId", mobileShop.getId(),
                                "inquiryType", "FITMENT_CHECK",
                                "message", "Does this fit A2403?"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Does this fit A2403?"));

        // 2. Review
        mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", prod.getId(),
                                "customerId", customer.getId(),
                                "rating", 5,
                                "productReview", "Crystal clear OLED",
                                "sellerReview", "Great technician"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5));

        // 3. Report as FAKE_LISTING -> automatically flags product
        MvcResult repRes = mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", prod.getId(),
                                "reporterId", customer.getId(),
                                "reportedSellerId", mobileShop.getId(),
                                "reason", "FAKE_LISTING",
                                "details", "Suspected aftermarket copy"
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        long reportId = objectMapper.readTree(repRes.getResponse().getContentAsString()).get("id").asLong();
        assertEquals(ProductStatus.FLAGGED, productRepository.findById(prod.getId()).orElseThrow().getStatus());

        // 4. Admin resolves report as RESOLVED_REMOVED -> product becomes REMOVED_BY_ADMIN
        mockMvc.perform(patch("/api/admin/report/" + reportId + "/resolve")
                        .param("status", "RESOLVED_REMOVED")
                        .param("adminNotes", "Confirmed non-OEM copy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED_REMOVED"));

        assertEquals(ProductStatus.REMOVED_BY_ADMIN, productRepository.findById(prod.getId()).orElseThrow().getStatus());

        // Analytics check
        mockMvc.perform(get("/api/admin/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").isNumber())
                .andExpect(jsonPath("$.activeListings").isNumber());
    }

    @Test
    void aiEndpointsWorkWithoutExternalApiKey() throws Exception {
        mockMvc.perform(post("/api/ai/compatibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "modelName", "Honda City 2013",
                                "partName", "Clutch",
                                "section", "AUTOMOTIVE"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compatible").value(true))
                .andExpect(jsonPath("$.matchingProducts", hasSize(greaterThanOrEqualTo(1))));

        // Part-number direct compatibility lookup
        mockMvc.perform(post("/api/ai/compatibility")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "modelName", "",
                                "partName", "",
                                "partNumber", "22200-RB0-005"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compatible").value(true));

        mockMvc.perform(get("/api/ai/smart-search").param("q", "cluch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.didYouMean").value(true))
                .andExpect(jsonPath("$.correctedQuery").value("clutch"));

        mockMvc.perform(post("/api/ai/identify-part")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "imageName", "iphone_oled.jpg",
                                "hints", "Cracked OLED display digitizer"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detectedSection").value("ELECTRONIC"))
                .andExpect(jsonPath("$.detectedCategory").value("Mobile Displays"));
    }
}
