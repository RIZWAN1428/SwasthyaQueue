package com.swasthyaqueue.backend.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.swasthyaqueue.backend.dto.AlertEvent;

@Service
public class AlertConsumer {
    //@KafkaListener — tells Spring: "keep listening to this topic, whenever a message arrives, run this method." It's automatic
    @KafkaListener(topics = "wait-time-alerts", groupId = "swasthya-alerts")

    public void handleAlert(AlertEvent event){
        System.out.println(">>> Kafka consumer received alert on thread: " + Thread.currentThread().getName());
        
        // Simulate slow SMS/email sending
        try{
            Thread.sleep(3000);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }

        System.out.println(">>> ALERT sent -> hospital " + event.getHospitalId()
            + ", token " + event.getTokenNumber()
            + " (" + event.getDepartmentName() + ") is almost up"
        );
    }
}
