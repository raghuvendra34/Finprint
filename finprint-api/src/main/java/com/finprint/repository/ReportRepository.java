package com.finprint.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprint.model.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ReportRepository {
    private static final long TTL_30_DAYS = 30L * 86_400;
    private final ObjectMapper mapper;
    private final String table;
    private final DynamoDbClient ddb;
    private final Map<String, SavedReport> memory = new ConcurrentHashMap<>();

    @Autowired
    public ReportRepository(ObjectMapper mapper, @Value("${finprint.ddb.table:}") String table) {
        this(mapper, table, table.isBlank() ? null : DynamoDbClient.create());
    }

    ReportRepository(ObjectMapper mapper, String table, DynamoDbClient ddb) {
        this.mapper = mapper; this.table = table; this.ddb = ddb;
    }

    public SavedReport save(SimulationRequest req, SimulationResult res) throws Exception {
        var report = new SavedReport(UUID.randomUUID().toString().substring(0, 8), Instant.now().getEpochSecond() + TTL_30_DAYS, req, res);
        if (ddb == null) { memory.put(report.id(), report); return report; }
        ddb.putItem(PutItemRequest.builder().tableName(table).item(Map.of(
            "id", AttributeValue.fromS(report.id()),
            "expiresAt", AttributeValue.fromN(String.valueOf(report.expiresAt())),
            "payload", AttributeValue.fromS(mapper.writeValueAsString(report))
        )).build());
        return report;
    }

    public Optional<SavedReport> findById(String id) throws Exception {
        if (ddb == null) return Optional.ofNullable(memory.get(id));
        var item = ddb.getItem(GetItemRequest.builder().tableName(table).key(Map.of("id", AttributeValue.fromS(id))).build()).item();
        return item == null || !item.containsKey("payload") ? Optional.empty() : Optional.of(mapper.readValue(item.get("payload").s(), SavedReport.class));
    }
}
