package com.finprint.ai;

import com.fasterxml.jackson.databind.*;
import com.finprint.model.CardTerms;
import jakarta.validation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;

@Service
public class GeminiTermExtractor {
    private static final String PROMPT = """
        Extract credit card or BNPL terms from the MITC text below into ONLY valid JSON matching:
        {"cardName":"string","annualApr":42.0,"minDuePercent":5.0,"minDueFloor":200.0,"losesGraceOnPartialPay":true,"forexMarkupPct":3.5,"taxPct":18.0,"lateFeeTiers":[{"maxBalance":500,"fee":0},{"maxBalance":20000,"fee":900}],"sourceClauses":["exact quote"]}
        Text:
        """;

    private final RestClient client;
    private final ObjectMapper mapper;
    private final Validator validator;
    private final String apiKey, model;

    public GeminiTermExtractor(RestClient.Builder builder, ObjectMapper mapper, Validator validator,
        @Value("${gemini.api-key:}") String apiKey, @Value("${gemini.model:gemini-3.5-flash-lite}") String model) {
        this.client = builder.baseUrl("https://generativelanguage.googleapis.com").build();
        this.mapper = mapper; this.validator = validator; this.apiKey = apiKey; this.model = model;
    }

    public CardTerms extract(String rawText) throws Exception {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("GEMINI_API_KEY is missing");
        var clipped = rawText.substring(0, Math.min(rawText.length(), 25_000));
        var body = Map.of(
            "contents", List.of(Map.of("parts", List.of(Map.of("text", PROMPT + clipped)))),
            "generationConfig", Map.of("responseMimeType", "application/json", "temperature", 0.0)
        );
        var root = client.post().uri("/v1beta/models/{m}:generateContent", model)
            .header("x-goog-api-key", apiKey).contentType(MediaType.APPLICATION_JSON).body(body)
            .retrieve().body(JsonNode.class);
        var terms = mapper.readValue(root.at("/candidates/0/content/parts/0/text").asText(), CardTerms.class);
        var violations = validator.validate(terms);
        if (!violations.isEmpty()) throw new ConstraintViolationException("AI extracted invalid terms", violations);
        return terms;
    }
}
