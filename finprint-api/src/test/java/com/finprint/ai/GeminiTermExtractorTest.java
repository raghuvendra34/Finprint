package com.finprint.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiTermExtractorTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private GeminiTermExtractor mockExtractor(String innerJson) throws Exception {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var envelope = mapper.writeValueAsString(Map.of("candidates", List.of(
            Map.of("content", Map.of("parts", List.of(Map.of("text", innerJson)))))));
        server.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
            .andExpect(header("x-goog-api-key", "test-key"))
            .andRespond(withSuccess(envelope, MediaType.APPLICATION_JSON));
        return new GeminiTermExtractor(builder, mapper, validator, "test-key", "gemini-3.5-flash-lite");
    }

    @Test
    void parsesValidStructuredJsonIntoCardTerms() throws Exception {
        var json = """
            {"cardName":"Apex Card","annualApr":42.0,"minDuePercent":5.0,"minDueFloor":200,"losesGraceOnPartialPay":true,"forexMarkupPct":3.5,"taxPct":18.0,"lateFeeTiers":[{"maxBalance":500,"fee":0}],"sourceClauses":["APR 42% p.a."]}""";
        var terms = mockExtractor(json).extract("sample mitc text");
        assertThat(terms.cardName()).isEqualTo("Apex Card");
        assertThat(terms.annualApr()).isEqualByComparingTo("42.0");
        assertThat(terms.lateFeeTiers()).hasSize(1);
    }

    @Test
    void rejectsHallucinatedOutOfRangeAprViaBeanValidation() throws Exception {
        var badJson = """
            {"cardName":"Bad AI","annualApr":999.0,"minDuePercent":5.0,"minDueFloor":200,"losesGraceOnPartialPay":true,"forexMarkupPct":3.5,"taxPct":18.0,"lateFeeTiers":[],"sourceClauses":[]}""";
        assertThatThrownBy(() -> mockExtractor(badJson).extract("sample")).isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void failsFastWhenApiKeyMissing() {
        var extractor = new GeminiTermExtractor(RestClient.builder(), mapper, validator, "", "gemini-3.5-flash-lite");
        assertThatThrownBy(() -> extractor.extract("text")).isInstanceOf(IllegalStateException.class);
    }
}
