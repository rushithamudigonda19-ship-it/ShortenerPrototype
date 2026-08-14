package com.example.aiurlshortener;

import com.Url.aiurlshortener.UrlShortenerApplication;
import com.Url.aiurlshortener.dto.CreateShortUrlRequest;
import com.Url.aiurlshortener.service.ShortUrlService;
import com.Url.aiurlshortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class ShortUrlServiceTest {

    @Autowired
    private ShortUrlService service;

    @Autowired
    private ShortUrlRepository repository;

    @Test
    void createAndResolve() {
        CreateShortUrlRequest req = new CreateShortUrlRequest();
        req.setLongUrl("https://www.example.com");

        var response = service.createShortUrl(req);
        assertNotNull(response.getShortCode());

        var resolved = service.resolveLongUrl(response.getShortCode());
        assertTrue(resolved.isPresent());
        assertEquals(req.getLongUrl(), resolved.get());
    }
}
