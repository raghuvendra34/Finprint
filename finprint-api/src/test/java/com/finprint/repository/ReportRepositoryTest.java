package com.finprint.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprint.engine.PayoffSimulator;
import com.finprint.model.*;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import java.math.BigDecimal;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportRepositoryTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final SimulationRequest req = new SimulationRequest(new BigDecimal("25000"), new BigDecimal("5000"), 0, CardPresets.ALL.getFirst());

    @Test
    void savesAndFindsInMemoryWhenTableBlank() throws Exception {
        var repo = new ReportRepository(mapper, "", null);
        var saved = repo.save(req, PayoffSimulator.simulate(req));
        assertThat(repo.findById(saved.id())).contains(saved);
        assertThat(repo.findById("missing")).isEmpty();
    }

    @Test
    void persistsAndReadsFromDynamoDbWhenTableConfigured() throws Exception {
        var ddb = mock(DynamoDbClient.class);
        var repo = new ReportRepository(mapper, "finprint-reports", ddb);
        var saved = repo.save(req, PayoffSimulator.simulate(req));
        verify(ddb).putItem(any(PutItemRequest.class));

        when(ddb.getItem(any(GetItemRequest.class))).thenReturn(GetItemResponse.builder()
            .item(Map.of("payload", AttributeValue.fromS(mapper.writeValueAsString(saved)))).build());
        assertThat(repo.findById(saved.id())).contains(saved);

        when(ddb.getItem(any(GetItemRequest.class))).thenReturn(GetItemResponse.builder().build());
        assertThat(repo.findById("nope")).isEmpty();
    }
}
