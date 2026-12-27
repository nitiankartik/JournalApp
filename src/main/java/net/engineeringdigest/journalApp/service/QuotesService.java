package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.api.response.QuotesResponse;
import net.engineeringdigest.journalApp.cache.AppCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class QuotesService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${quotesService.api.get:}")
    private String GET_API;

    @Autowired
    private AppCache appCache;

//    @Value("${quotesService.api.post:}")
//    private String POST_API;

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
        String POST_API = appCache.appCache.get(AppCache.keys.QUOTES_SERVICE_POST_API.toString());
        ResponseEntity<QuotesResponse> response = restTemplate.exchange(POST_API, HttpMethod.POST, quotesResponseHttpEntity, QuotesResponse.class);
        return response.getBody();
    }


}
