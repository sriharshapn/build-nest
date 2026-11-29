package com.homebuild.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homebuild.backend.dto.BlueprintRequestDto;
import com.homebuild.backend.dto.InteriorRecommendationRequest;
import com.homebuild.backend.dto.LandRequest;
import com.homebuild.backend.dto.ProfessionalRecommendationRequest;
import com.homebuild.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HomebuildApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Autowired private LandRepository landRepository;
    @Autowired private BlueprintRepository blueprintRepository;
    @Autowired private InteriorDesignRepository interiorDesignRepository;
    @Autowired private SupplierRepository supplierRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ProfessionalRepository professionalRepository;

    @Test
    void sampleDataIsInitializedWithExpectedCounts() {
        assertThat(landRepository.count()).isEqualTo(15);
        assertThat(blueprintRepository.count()).isEqualTo(15);
        assertThat(interiorDesignRepository.count()).isEqualTo(20);
        assertThat(supplierRepository.count()).isEqualTo(10);
        assertThat(productRepository.count()).isEqualTo(30);
        assertThat(professionalRepository.count()).isEqualTo(20);
    }

    @Test
    void landEndpointsWorkEndToEnd() throws Exception {
        mockMvc.perform(get("/api/lands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());

        mockMvc.perform(get("/api/lands/search").param("city", "Bengaluru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(6));

        mockMvc.perform(get("/api/lands/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));

        LandRequest newLand = new LandRequest();
        newLand.setTitle("Test Plot in Hebbal");
        newLand.setLocation("Hebbal");
        newLand.setCity("Bengaluru");
        newLand.setState("Karnataka");
        newLand.setAddress("Hebbal Ring Road, Bengaluru");
        newLand.setPlotAreaSqFt(1200.0);
        newLand.setPrice(new BigDecimal("6000000"));
        newLand.setLandType("RESIDENTIAL");
        newLand.setSellerName("Test Seller");
        newLand.setSellerPhone("+91-9999999999");

        mockMvc.perform(post("/api/lands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newLand)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.pricePerSqFt").value(5000.0));
    }

    @Test
    void blueprintRecommendationWorksAndSavesRequest() throws Exception {
        BlueprintRequestDto req = new BlueprintRequestDto();
        req.setPlotLengthFt(30.0);
        req.setPlotWidthFt(40.0);
        req.setFloors(2);
        req.setBedrooms(3);
        req.setBathrooms(3);
        req.setBudget(new BigDecimal("4500000"));
        req.setPreferredArchitecturalStyle("MODERN");
        req.setPreferredOrientation("EAST");

        mockMvc.perform(post("/api/blueprints/recommend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].matchScore").isNumber())
                .andExpect(jsonPath("$.data[0].blueprint.blueprintName").exists());
    }

    @Test
    void interiorRecommendationMatchesLivingRoomModernWhiteTiles() throws Exception {
        InteriorRecommendationRequest req = new InteriorRecommendationRequest();
        req.setRoomType("LIVING_ROOM");
        req.setFlooringType("TILES");
        req.setFlooringColour("WHITE");
        req.setInteriorStyle("MODERN");
        req.setBudget(new BigDecimal("200000"));

        mockMvc.perform(post("/api/interiors/recommend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].design.roomType").value("LIVING_ROOM"))
                .andExpect(jsonPath("$.data[0].design.designName").value("Modern Elegance Living"))
                .andExpect(jsonPath("$.data[0].matchScore").value(90));
    }

    @Test
    void roomwrightFrontendAuthCombinationsAndAiEndpointsWork() throws Exception {
        // 1. Combinations endpoint returns 20 Roomwright-formatted designs
        mockMvc.perform(get("/api/combinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[0].c_wall").exists());

        // 2. Register & login user
        String regJson = "{\"name\":\"Asha\",\"email\":\"asha@example.com\",\"password\":\"secret123\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Asha"));

        String loginJson = "{\"email\":\"asha@example.com\",\"password\":\"secret123\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("asha@example.com"));

        // 3. Toggle save on combination 1 for user 1
        mockMvc.perform(post("/api/combinations/1/save").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.on").value(true));

        // 4. AI-ready fallback endpoints
        mockMvc.perform(post("/api/ai/visualize-room")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roomType\":\"Living room\",\"style\":\"Modern\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiReady").value(true))
                .andExpect(jsonPath("$.data.palette.accent").value("#2f6f6a"));

        mockMvc.perform(post("/api/ai/estimate-budget")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"builtUpAreaSqFt\":1500,\"floors\":2,\"finishQuality\":\"STANDARD\",\"targetBudget\":3500000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiReady").value(true))
                .andExpect(jsonPath("$.data.withinTargetBudget").value(true));
    }

    @Test
    void productAndProfessionalEndpointsWork() throws Exception {
        mockMvc.perform(get("/api/products/availability").param("city", "Bengaluru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());

        mockMvc.perform(get("/api/products/category/TILES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));

        ProfessionalRecommendationRequest profReq = new ProfessionalRecommendationRequest();
        profReq.setCategory("ARCHITECT");
        profReq.setCity("Bengaluru");
        profReq.setMinExperienceYears(5);

        mockMvc.perform(post("/api/professionals/recommend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].professional.category").value("ARCHITECT"));
    }

    @Test
    void colourStudioEndpointsWorkEndToEnd() throws Exception {
        mockMvc.perform(get("/api/colours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(50));

        mockMvc.perform(get("/api/colours").param("category", "Pastels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(5));

        mockMvc.perform(get("/api/colours/harmonies").param("hex", "#2F6F6A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.complementary").isArray())
                .andExpect(jsonPath("$.data.monochromatic").isArray())
                .andExpect(jsonPath("$.data.analogous").isArray())
                .andExpect(jsonPath("$.data.triadic").isArray());

        String paletteJson = "{\"paletteName\":\"My Coastal Living\",\"roomType\":\"Living room\",\"interiorStyle\":\"Modern\",\"budget\":200000,"
                + "\"wallsHex\":\"#D9D4CC\",\"ceilingHex\":\"#F4F2EE\",\"flooringHex\":\"#B9A58C\",\"doorsHex\":\"#8A6A4A\","
                + "\"woodworkHex\":\"#8A6A4A\",\"furnitureHex\":\"#2F6F6A\",\"accentHex\":\"#2F6F6A\"}";
        mockMvc.perform(post("/api/palettes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paletteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.paletteName").value("My Coastal Living"));

        mockMvc.perform(post("/api/colours/design-suggestions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roomType\":\"Living room\",\"style\":\"Modern\",\"budget\":200000,\"wallsHex\":\"#D9D4CC\",\"flooringHex\":\"#B9A58C\",\"woodworkHex\":\"#8A6A4A\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendedDesigns").isArray());
    }

    @Test
    void floorPlanStudioEndpointsWorkEndToEnd() throws Exception {
        String planPayload = "{\"planName\":\"My 30x40 Home\",\"plotLengthFt\":40,\"plotWidthFt\":30,\"floors\":1,"
                + "\"planJson\":\"{\\\"version\\\":4,\\\"state\\\":{\\\"objects\\\":[]}}\","
                + "\"roomMetadataJson\":\"[{\\\"label\\\":\\\"Living Room\\\",\\\"areaSqFt\\\":220}]\"}";

        mockMvc.perform(post("/api/floor-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(planPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.planName").value("My 30x40 Home"))
                .andExpect(jsonPath("$.data.estimatedBudgetInr").isNumber());

        mockMvc.perform(get("/api/floor-plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].planName").value("My 30x40 Home"));

        mockMvc.perform(post("/api/floor-plans/match-blueprints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"plotLengthFt\":40,\"plotWidthFt\":30,\"floors\":1,\"bedrooms\":2,\"bathrooms\":2,\"budget\":4000000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }
}
