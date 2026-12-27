package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.api.response.QuotesResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class QuotesService {

    @Autowired
    private RestTemplate restTemplate;

    private static final String API = "https://bored-api.appbrewery.com/random";

    public QuotesResponse getQuote() {
        ResponseEntity<QuotesResponse> response = restTemplate.exchange(API, HttpMethod.GET, null, QuotesResponse.class);
        return response.getBody();
    }


}
