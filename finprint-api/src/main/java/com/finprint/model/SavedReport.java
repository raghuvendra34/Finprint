package com.finprint.model;

public record SavedReport(String id, long expiresAt, SimulationRequest request, SimulationResult result) {}
