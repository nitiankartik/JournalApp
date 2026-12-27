package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.api.response.QuotesResponse;
import net.engineeringdigest.journalApp.cache.AppCache;
import net.engineeringdigest.journalApp.constants.CommonConstants;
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

    @Autowired
    RedisService redisService;

    public QuotesResponse getQuote(String type) {
        QuotesResponse quotesResponse = redisService.get("type_of_" + type, QuotesResponse.class);
        if(quotesResponse != null) {
            return quotesResponse;
        }
        String url = GET_API.replace(CommonConstants.TYPE, type);
        ResponseEntity<QuotesResponse[]> response = restTemplate.exchange(url, HttpMethod.GET, null, QuotesResponse[].class);
        QuotesResponse[] body = response.getBody();
        if(body != null) {
            redisService.set("type_of_"+type, body[(int) (Math.random() * body.length)], 300L);
        }
        return (body != null && body.length > 0) ? body[(int) (Math.random() * body.length)] : null;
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
