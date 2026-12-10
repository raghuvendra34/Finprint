package com.finprint.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprint.ai.GeminiTermExtractor;
import com.finprint.engine.PayoffSimulator;
import com.finprint.model.*;
import com.finprint.repository.ReportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FinPrintController.class)
class FinPrintControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @MockitoBean GeminiTermExtractor extractor;
    @MockitoBean ReportRepository repo;

    private final SimulationRequest sampleReq = new SimulationRequest(new BigDecimal("50000"), null, 0, CardPresets.ALL.getFirst());

    @Test
    void listsPresetsAndHealth() throws Exception {
        mvc.perform(get("/api/v1/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
        mvc.perform(get("/api/v1/cards/presets")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void runsSimulationAndRejectsInvalidSpend() throws Exception {
        mvc.perform(post("/api/v1/simulations/run").contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(sampleReq)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.traps.length()").value(3));

        var bad = new SimulationRequest(new BigDecimal("-10"), null, 0, CardPresets.ALL.getFirst());
        mvc.perform(post("/api/v1/simulations/run").contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(bad)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void analyzesRawTextAndRejectsEmptyInput() throws Exception {
        when(extractor.extract("APR 43.2%")).thenReturn(CardPresets.ALL.getFirst());
        mvc.perform(multipart("/api/v1/cards/analyze").param("rawText", "APR 43.2%"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.terms.cardName").value("Standard Rewards Card (India)"));

        mvc.perform(multipart("/api/v1/cards/analyze")).andExpect(status().isBadRequest());
    }

    @Test
    void createsAndFetchesSharedReport() throws Exception {
        var saved = new SavedReport("abc12345", 9999999999L, sampleReq, PayoffSimulator.simulate(sampleReq));
        when(repo.save(any(), any())).thenReturn(saved);
        when(repo.findById("abc12345")).thenReturn(Optional.of(saved));
        when(repo.findById("missing")).thenReturn(Optional.empty());

        mvc.perform(post("/api/v1/reports").contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(sampleReq)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.reportId").value("abc12345"));
        mvc.perform(get("/api/v1/reports/abc12345")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value("abc12345"));
        mvc.perform(get("/api/v1/reports/missing")).andExpect(status().isNotFound());
    }
}
