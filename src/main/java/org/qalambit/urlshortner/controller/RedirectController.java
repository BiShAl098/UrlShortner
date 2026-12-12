package org.qalambit.urlshortner.controller;

import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;

    @GetMapping("/{code:[A-Za-z0-9_-]{3,16}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = urlService.resolve(code);
        return ResponseEntity.status(HttpStatus.FOUND)      // 302
                .location(URI.create(target))
                .build();
    }
}
