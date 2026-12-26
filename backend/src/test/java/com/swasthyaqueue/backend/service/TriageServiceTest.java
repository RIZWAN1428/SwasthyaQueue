package com.swasthyaqueue.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.swasthyaqueue.backend.client.OcrClient;

@ExtendWith(MockitoExtension.class)
class TriageServiceTest {

    private static final List<String> DEPARTMENTS = List.of("Neurology", "Cardiology");

    @Mock
    private OcrClient ocrClient;

    @InjectMocks
    private TriageService triageService;

    private Map<String, Object> suggestWhenLlmReturns(Object department, Object severity) {
        Map<String, Object> answer = new HashMap<>();
        answer.put("department", department);
        answer.put("severity", severity);
        answer.put("reason", "chest pain");
        when(ocrClient.triage("pain", DEPARTMENTS)).thenReturn(answer);
        return triageService.suggest("pain", DEPARTMENTS);
    }

    private void assertRejected(Object department, Object severity) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> suggestWhenLlmReturns(department, severity));
        assertEquals(HttpStatus.BAD_GATEWAY, ex.getStatusCode());
    }

    @Test
    void validAnswer_isReturned() {
        Map<String, Object> result = suggestWhenLlmReturns("Cardiology", 5);

        assertEquals(Map.of("department", "Cardiology", "severity", 5, "reason", "chest pain"), result);
    }

    @Test
    void looselyFormattedAnswer_isNormalised() {
        Map<String, Object> result = suggestWhenLlmReturns(" cardiology ", "4");

        assertEquals("Cardiology", result.get("department"));
        assertEquals(4, result.get("severity"));
    }

    @Test
    void severityOutsideOneToFive_isRejected() {
        assertRejected("Cardiology", 9);
        assertRejected("Cardiology", 0);
    }

    @Test
    void severityThatIsNotAWholeNumber_isRejected() {
        assertRejected("Cardiology", 3.5);
        assertRejected("Cardiology", "high");
        assertRejected("Cardiology", null);
    }

    @Test
    void unknownDepartment_isRejected() {
        assertRejected("Dentistry", 3);
        assertRejected(null, 3);
    }
}
