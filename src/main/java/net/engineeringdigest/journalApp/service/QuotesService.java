package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.api.response.QuotesResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class QuotesService {

    @Autowired
    private RestTemplate restTemplate;

    private static final String GET_API = "https://bored-api.appbrewery.com/random";
    private static final String POST_API = "https://jsonplaceholder.typicode.com/posts";

    public QuotesResponse getQuote() {
        ResponseEntity<QuotesResponse> response = restTemplate.exchange(GET_API, HttpMethod.GET, null, QuotesResponse.class);
        return response.getBody();
    }

    public QuotesResponse postQuote() {
        String payload = "{\n" +
                "    \"title\": \"Kartik is a Software Engineer \",\n" +
                "    \"body\": \"bar\",\n" +
                "    \"userId\": 1\n" +
                "}";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<?> quotesResponseHttpEntity = new HttpEntity<>(payload, httpHeaders);
        ResponseEntity<QuotesResponse> response = restTemplate.exchange(POST_API, HttpMethod.POST, quotesResponseHttpEntity, QuotesResponse.class);
        return response.getBody();
    }


}
