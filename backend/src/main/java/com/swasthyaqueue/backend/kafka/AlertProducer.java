package com.swasthyaqueue.backend.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.swasthyaqueue.backend.dto.AlertEvent;

@Service
public class AlertProducer {

    //KafkaTemplate — Spring's built-in class for sending messages to Kafka
    private final KafkaTemplate<String, AlertEvent> kafkaTemplate;

    public AlertProducer(KafkaTemplate<String, AlertEvent> kafkaTemplate ){
        this.kafkaTemplate  = kafkaTemplate;
    }

    public void sendAlert(AlertEvent event){
        //"wait-time-alerts" — the topic name.
        //Think of it like a WhatsApp group name. Producers send to this group, consumers listen to this group.
        kafkaTemplate.send("wait-time-alerts", event);
        System.out.println(">>> Alert sent to Kafka: " + event.getTokenNumber());
    }
}
