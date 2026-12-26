/* The LLM's answer goes through TriageService, which checks the department and severity
 before the result reaches the form.
*/
package com.swasthyaqueue.backend.controller;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swasthyaqueue.backend.service.TriageService;

@RestController 
@RequestMapping ("/api/triage")

public class TriageController{

    @Autowired 
    private TriageService triageService;

    @PostMapping 
    public Map<String, Object> triage(@RequestBody Map<String, Object> request){
        String symptoms = (String) request.get("symptoms");
        List<String> departments = (List<String>)  request.get("departments");

        return triageService.suggest(symptoms, departments);
    }

}