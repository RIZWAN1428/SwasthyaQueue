package com.swasthyaqueue.backend.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;

import com.swasthyaqueue.backend.dto.AlertEvent;
import com.swasthyaqueue.backend.kafka.AlertProducer;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private KafkaTemplate<String, AlertEvent> kafkaTemplate;

    @Mock
    private AlertService alertService;

    private AlertProducer alertProducer;
    private final AlertEvent event = new AlertEvent(1L, "C-001", "Cardiology");

    @BeforeEach
    void setUp() {
        alertProducer = new AlertProducer(kafkaTemplate, new SimpleMeterRegistry(), alertService);
    }

    @Test
    void kafkaUp_usesKafkaOnly() {
        when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

        alertProducer.sendAlert(event);

        verifyNoInteractions(alertService);
    }

    @Test
    void kafkaDown_fallsBackToBackgroundAlert() {
        when(kafkaTemplate.send(anyString(), any())).thenThrow(new KafkaException("down"));

        alertProducer.sendAlert(event);

        verify(alertService).sendAlert(1L, "C-001", "Cardiology");
    }
}
