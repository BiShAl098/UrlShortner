package org.qalambit.urlshortner.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UrlCodeResponseDto;
import org.qalambit.urlshortner.dto.UrlRequestDto;
import org.qalambit.urlshortner.service.UrlService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

    @PostMapping("/links")
    public ResponseEntity<UrlCodeResponseDto> urlToCode(@Valid @RequestBody UrlRequestDto urlRequest, @AuthenticationPrincipal Jwt jwt){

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

    @DeleteMapping("/links/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCode(@AuthenticationPrincipal Jwt jwt, @PathVariable String code)
    {
         urlService.delete(Long.valueOf(jwt.getSubject()), code);
    }

@GetMapping("/links")
public Page<UrlCodeResponseDto> myLinks(
        @AuthenticationPrincipal Jwt jwt,
        @RequestParam(required = false) String host,
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
    return urlService.listMine(Long.valueOf(jwt.getSubject()), host, pageable);
}


}


