package com.finprint.controller;

import com.finprint.ai.*;
import com.finprint.engine.*;
import com.finprint.model.*;
import com.finprint.repository.ReportRepository;
import jakarta.validation.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "${finprint.cors.origins:*}")
public class FinPrintController {
    private final GeminiTermExtractor extractor;
    private final ReportRepository repo;

    public FinPrintController(GeminiTermExtractor extractor, ReportRepository repo) {
        this.extractor = extractor; this.repo = repo;
    }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "ok"); }

    @GetMapping("/cards/presets")
    public List<CardTerms> presets() { return CardPresets.ALL; }

    @PostMapping(value = "/cards/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> analyze(@RequestPart(required = false) MultipartFile file, @RequestParam(required = false) String rawText) throws Exception {
        var text = (file != null && !file.isEmpty()) ? PdfExtractor.extractText(file.getBytes()) : rawText;
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Upload a PDF file or paste MITC text");
        var terms = extractor.extract(text);
        return Map.of("terms", terms, "traps", TrapDetector.detectTraps(terms));
    }

    @PostMapping("/simulations/run")
    public SimulationResult simulate(@Valid @RequestBody SimulationRequest req) { return PayoffSimulator.simulate(req); }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createReport(@Valid @RequestBody SimulationRequest req) throws Exception {
        var saved = repo.save(req, PayoffSimulator.simulate(req));
        return Map.of("reportId", saved.id(), "shareUrl", "/report/" + saved.id(), "report", saved);
    }

    @GetMapping("/reports/{id}")
    public SavedReport getReport(@PathVariable String id) throws Exception {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
    }

    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(Exception e) { return Map.of("error", e.getMessage()); }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> unavailable(Exception e) { return Map.of("error", e.getMessage()); }
}
