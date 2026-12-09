package org.qalambit.urlshortner.controller;

import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UrlCodeResponseDto;
import org.qalambit.urlshortner.dto.UrlRequestDto;
import org.qalambit.urlshortner.service.UrlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/url")
    public ResponseEntity<UrlCodeResponseDto> urlToCode(@RequestBody UrlRequestDto urlRequest, @AuthenticationPrincipal Jwt jwt){

        UrlCodeResponseDto url = urlService.createShortLink( Long.valueOf( jwt.getSubject()), urlRequest.url() );
        return ResponseEntity.status(HttpStatus.CREATED).body(url);
    }
    @PutMapping("/links/{code}/regenerate")
    public UrlCodeResponseDto regenerate(@PathVariable String code, @AuthenticationPrincipal Jwt jwt) {
        return urlService.regenerate(Long.valueOf(jwt.getSubject()), code);
    }

    @PostMapping("/url/link/code")
    public ResponseEntity<UrlCodeResponseDto> getUrlCode(@AuthenticationPrincipal Jwt jwt, @RequestBody UrlRequestDto urlRequest){
        UrlCodeResponseDto url = urlService.getShortLink(Long.valueOf(jwt.getSubject()), urlRequest.url());
        return ResponseEntity.status(HttpStatus.FOUND).body(url);
    }

    @DeleteMapping("/link/{code}")
    public void deleteCode(@AuthenticationPrincipal Jwt jwt, @PathVariable String code)
    {
         urlService.delete(Long.valueOf(jwt.getSubject()), code);
    }


}


