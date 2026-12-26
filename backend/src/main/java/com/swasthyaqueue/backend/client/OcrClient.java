package com.swasthyaqueue.backend.client;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.swasthyaqueue.backend.dto.OcrResult;

import org.springframework.beans.factory.annotation.Value;

@Component 
public class OcrClient {

       // Spring’s tool for calling another web service.
        private final RestClient restClient;

        public OcrClient(@Value("${ocr.service.url}") String baseUrl){
            JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
            //without a timeout, a stuck OCR service would hold one of your request threads forever.
            factory.setReadTimeout(Duration.ofSeconds(60));

            this.restClient = RestClient.builder()
                    .baseUrl(baseUrl)
                    .requestFactory(factory)
                    .build();

        }

        public OcrResult extract(String fileName, byte[] data){
            //an upload must have a file name, or the Python side treats it as an ordinary form field and not a file
            ByteArrayResource resource = new ByteArrayResource(data){
                @Override 
                public String getFilename(){
                    return  fileName;
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);
            //.retrieve().body(OcrResult.class): send the request, then convert the JSON reply into our record.
            try{
                return restClient.post()
                        .uri("/extract")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(body)
                        .retrieve()
                        .body(OcrResult.class);
            //if the Python service is stopped, we throw one clear message instead of a long network error.
            }catch(RestClientException e){
                    throw new IllegalStateException("The document reader is not available right now.", e);
            }
        }

        public int embed(Long documentId, Long hospitalId, Long patientId, String  text){
            Map<String, Object> body = Map.of(
                "document_id", documentId,
                "hospital_id", hospitalId,
                "patient_id", patientId,
                "text", text
            );

            try{
                Map<?, ?> result = restClient.post()
                        .uri("/embed")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
                
                return result != null ? ((Number) result.get("chunks_stored")).intValue() : 0;
            } catch (RestClientException e){
                throw new IllegalStateException("Could not embed the document.", e);
            }
        }

        public List<Map<String, Object>> search(Long hospitalId, Long patientId, String question){
            Map<String, Object> body = Map.of(
                "hospital_id", hospitalId,
                "patient_id", patientId,
                "question", question
            );

            try{
                Map<?, ?> result = restClient.post()
                            .uri("/search")
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(body)
                            .retrieve()
                            .body(Map.class);

                return result != null ? (List<Map<String, Object>>) result.get("results") : List.of();

            }catch (RestClientException e) {
                throw new IllegalStateException("Search is not available right now.", e);
            }
        }

        public Map<String, Object> ask(Long hospitalId, Long patientId, String question){
            Map<String, Object> body = Map.of(
                "hospital_id", hospitalId,
                "patient_id", patientId,
                "question", question
            );

            try{
                return restClient.post()
                        .uri("/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
            } catch (RestClientException e){
                throw new IllegalArgumentException("The document assistant is not available right now.", e);
            }
        }

        //Triage system
        public Map<String, Object> triage(String symptoms, List<String> departments){
            Map<String, Object> body = Map.of(
                "symptoms", symptoms,
                "departments", departments
            );

            try{
                return restClient.post()
                .uri("/triage")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);
            }catch(RestClientException e){
                throw new IllegalStateException("Triage service is not available right now.", e);
            }
        }   

        //Patient chatbot
        public Map<String, Object> chat(String message){
            try{
                return restClient.post()
                .uri("/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("message", message))
                .retrieve()
                .body(Map.class);
            }catch(RestClientException e){
                throw new IllegalStateException("The chat assistant is not available right now.", e);
            }
        }

}
