/* we're calling OcrClient directly here, no service layer in between.
 Why? Because there's no business logic to add — we're just passing data through to the Python service and returning the result. Adding a service class just to forward the call would be unnecessary boilerplate.
*/
package com.swasthyaqueue.backend.controller;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swasthyaqueue.backend.client.OcrClient;

@RestController 
@RequestMapping ("/api/triage")

public class TriageController{

    @Autowired 
    private OcrClient ocrClient;

    @PostMapping 
    public Map<String, Object> triage(@RequestBody Map<String, Object> request){
        String symptoms = (String) request.get("symptoms");
        List<String> departments = (List<String>)  request.get("departments");

        return  ocrClient.triage(symptoms, departments);
    }

}