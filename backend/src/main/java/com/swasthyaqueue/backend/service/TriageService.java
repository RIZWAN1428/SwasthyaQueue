package com.swasthyaqueue.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.swasthyaqueue.backend.client.OcrClient;

//An LLM can return anything, so its answer is checked here before staff see it.
@Service
public class TriageService {

    private static final int MIN_SEVERITY = 1;
    private static final int MAX_SEVERITY = 5;

    @Autowired
    private OcrClient ocrClient;

    public Map<String, Object> suggest(String symptoms, List<String> departments) {
        Map<String, Object> result = ocrClient.triage(symptoms, departments);
        if (result == null) {
            throw invalid("empty response");
        }

        Object reason = result.get("reason");
        return Map.of(
            "department", validDepartment(result.get("department"), departments),
            "severity", validSeverity(result.get("severity")),
            "reason", reason == null ? "" : reason.toString()
        );
    }

    //Returns our own spelling of the name, because the form matches it exactly.
    private String validDepartment(Object value, List<String> departments) {
        String name = String.valueOf(value).trim();
        return departments.stream()
                .filter(d -> d.trim().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> invalid("unknown department"));
    }

    //Accepts 4, 4.0 and "4". Out-of-range values are rejected, not clamped: a 9 is a bad answer, not a 5.
    private int validSeverity(Object value) {
        int severity;
        try {
            severity = new BigDecimal(String.valueOf(value).trim()).intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw invalid("severity is not a whole number");
        }
        if (severity < MIN_SEVERITY || severity > MAX_SEVERITY) {
            throw invalid("severity must be between 1 and 5");
        }
        return severity;
    }

    private ResponseStatusException invalid(String detail) {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid triage suggestion: " + detail);
    }
}
