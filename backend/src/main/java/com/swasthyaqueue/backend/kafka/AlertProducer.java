package com.swasthyaqueue.backend.kafka;

import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.swasthyaqueue.backend.dto.AlertEvent;
import com.swasthyaqueue.backend.service.AlertService;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Service
public class AlertProducer {

    //KafkaTemplate — Spring's built-in class for sending messages to Kafka
    private final KafkaTemplate<String, AlertEvent> kafkaTemplate;
    private final Counter alertCounter;
    private final AlertService alertService;

    public AlertProducer(KafkaTemplate<String, AlertEvent> kafkaTemplate ,MeterRegistry meterRegistry, AlertService alertService){
        this.alertService = alertService;
        this.kafkaTemplate  = kafkaTemplate;
        this.alertCounter = Counter.builder("swasthya_alerts_sent_total")
                .description("Total wait-time alerts sent to Kafka")
                .register(meterRegistry);
    }

    public void sendAlert(AlertEvent event){
        //"wait-time-alerts" — the topic name.
        //Think of it like a WhatsApp group name. Producers send to this group, consumers listen to this group.
        try{
            kafkaTemplate.send("wait-time-alerts", event).whenComplete((result, error) -> {
                if(error != null) sendWithoutKafka(event);
            });
        }catch(KafkaException e){
            sendWithoutKafka(event);
            return;
        }
        alertCounter.increment();
        System.out.println(">>> Alert sent to Kafka: " + event.getTokenNumber());
    }

    //The live server has no Kafka, so the alert goes out on a background thread instead.
    private void sendWithoutKafka(AlertEvent event){
        alertService.sendAlert(event.getHospitalId(), event.getTokenNumber(), event.getDepartmentName());
    }
}
