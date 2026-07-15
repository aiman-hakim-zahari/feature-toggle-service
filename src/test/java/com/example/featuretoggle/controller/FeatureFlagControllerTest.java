package com.example.featuretoggle.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.featuretoggle.dto.EvaluationReason;
import com.example.featuretoggle.dto.FeatureFlagResponse;
import com.example.featuretoggle.dto.FlagEvaluationResponse;
import com.example.featuretoggle.exception.DuplicateFlagKeyException;
import com.example.featuretoggle.exception.FlagNotFoundException;
import com.example.featuretoggle.exception.MissingUserIdException;
import com.example.featuretoggle.service.FeatureFlagService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FeatureFlagController.class)
class FeatureFlagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeatureFlagService service;

    private static FeatureFlagResponse sampleResponse(String key, boolean enabled, int rollout) {
        return new FeatureFlagResponse(
            1L, key, "Sample", "A sample flag", enabled, rollout,
            LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void createReturns201() throws Exception {
        when(service.create(any())).thenReturn(sampleResponse("new-flag", true, 50));

        mockMvc.perform(post("/api/flags")
                .contentType("application/json")
                .content("""
                    {"flagKey":"new-flag","name":"New Flag","description":"desc","enabled":true,"rolloutPercentage":50}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.flagKey").value("new-flag"))
            .andExpect(jsonPath("$.rolloutPercentage").value(50));
    }

    @Test
    void createReturns409OnDuplicateKey() throws Exception {
        when(service.create(any())).thenThrow(new DuplicateFlagKeyException("dupe"));

        mockMvc.perform(post("/api/flags")
                .contentType("application/json")
                .content("""
                    {"flagKey":"dupe","name":"Dupe","enabled":true,"rolloutPercentage":100}
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.error").value("Conflict"))
            .andExpect(jsonPath("$.path").value("/api/flags"));
    }

    @Test
    void createReturns400WhenRolloutPercentageOutOfRange() throws Exception {
        mockMvc.perform(post("/api/flags")
                .contentType("application/json")
                .content("""
                    {"flagKey":"bad","name":"Bad","enabled":true,"rolloutPercentage":150}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("rolloutPercentage")));
    }

    @Test
    void createReturns400WhenFlagKeyBlank() throws Exception {
        mockMvc.perform(post("/api/flags")
                .contentType("application/json")
                .content("""
                    {"flagKey":"","name":"No Key","enabled":true,"rolloutPercentage":100}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("flagKey")));
    }

    @Test
    void listReturnsPagedFlags() throws Exception {
        Page<FeatureFlagResponse> page =
            new PageImpl<>(List.of(sampleResponse("a", true, 100)), PageRequest.of(0, 20), 1);
        when(service.list(any())).thenReturn(page);

        mockMvc.perform(get("/api/flags"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].flagKey").value("a"))
            .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void getByKeyReturnsFlag() throws Exception {
        when(service.getByKey("a")).thenReturn(sampleResponse("a", true, 100));

        mockMvc.perform(get("/api/flags/a"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.flagKey").value("a"));
    }

    @Test
    void getByKeyReturns404WhenMissing() throws Exception {
        when(service.getByKey("missing")).thenThrow(new FlagNotFoundException("missing"));

        mockMvc.perform(get("/api/flags/missing"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void updateReturnsUpdatedFlag() throws Exception {
        when(service.update(eq("a"), any())).thenReturn(sampleResponse("a", false, 20));

        mockMvc.perform(put("/api/flags/a")
                .contentType("application/json")
                .content("""
                    {"name":"Renamed","description":"desc","enabled":false,"rolloutPercentage":20}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rolloutPercentage").value(20))
            .andExpect(jsonPath("$.enabled").value(false));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/flags/a"))
            .andExpect(status().isNoContent());

        verify(service).delete("a");
    }

    @Test
    void toggleReturnsFlippedFlag() throws Exception {
        when(service.toggle("a")).thenReturn(sampleResponse("a", true, 100));

        mockMvc.perform(patch("/api/flags/a/toggle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void evaluateReturnsResult() throws Exception {
        when(service.evaluate("beta-search", "carol"))
            .thenReturn(new FlagEvaluationResponse("beta-search", true, EvaluationReason.ROLLOUT_INCLUDED));

        mockMvc.perform(get("/api/flags/beta-search/evaluate").param("userId", "carol"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.flagKey").value("beta-search"))
            .andExpect(jsonPath("$.enabled").value(true))
            .andExpect(jsonPath("$.reason").value("ROLLOUT_INCLUDED"));
    }

    @Test
    void evaluateReturns400WhenUserIdMissingForPartialRollout() throws Exception {
        when(service.evaluate("beta-search", null)).thenThrow(new MissingUserIdException("beta-search"));

        mockMvc.perform(get("/api/flags/beta-search/evaluate"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }
}
