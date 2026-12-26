package com.swasthyaqueue.backend.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.swasthyaqueue.backend.client.OcrClient;

@Service
public class ChatService {

    //The endpoint is public and every message costs LLM tokens, so very long ones are refused.
    static final int MAX_MESSAGE_LENGTH = 1000;

    @Autowired
    private OcrClient ocrClient;

    public Map<String, Object> reply(String message) {
        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please type a message.");
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The message is too long.");
        }
        return ocrClient.chat(message.trim());
    }
}
