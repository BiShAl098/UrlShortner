package org.qalambit.urlshortner.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UrlCodeResponseDto;
import org.qalambit.urlshortner.dto.UserResponse;
import org.qalambit.urlshortner.entity.Urls;
import org.qalambit.urlshortner.entity.User;
import org.qalambit.urlshortner.helper.ShortCodeGenerator;
import org.qalambit.urlshortner.repository.UrlRepository;
import org.qalambit.urlshortner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URISyntaxException;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final ShortCodeGenerator shortCodeGenerator;
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;


    @Transactional
    public UrlCodeResponseDto createShortLink(Long userId, String link) {
        String clean = link.trim();
        validateUrl(clean);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized user"));

        Urls url = new Urls();
        url.setOwner(user);
        url.setRealUrl(clean);
        url.setShortCode(uniqueCode());

        try {
            Urls saved = urlRepository.saveAndFlush(url);
           return urlToUrlCodeResponse(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already shortened this URL");
        }
    }

    private UrlCodeResponseDto urlToUrlCodeResponse(Urls url){
        return new UrlCodeResponseDto(
               url.getRealUrl(),
               url.getShortCode(),
                baseUrl+ "/" +url.getShortCode());
    }

    public UrlCodeResponseDto getShortLink(Long userId, String link) {
        String clean = link.trim();
        validateUrl(clean);

        Urls url = urlRepository.findByRealUrlAndOwnerId(link, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));

        return urlToUrlCodeResponse(url);
    }


    @Transactional
    public void delete(Long userId, String code) {
        Urls url = urlRepository.findByShortCodeAndOwnerId(code, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));
        urlRepository.delete(url);
    }



    private void validateUrl(String raw) {
        try {
            URI uri = new URI(raw.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null
                    || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException();
            }
        } catch (URISyntaxException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid URL");
        }
    }

    @Transactional
    public UrlCodeResponseDto regenerate(Long userId, String oldCode) {
        Urls url = urlRepository.findByShortCodeAndOwnerId(oldCode, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));

        url.setShortCode(uniqueCode());

        try {
            Urls saved = urlRepository.saveAndFlush(url);
            return new UrlCodeResponseDto(saved.getRealUrl(), saved.getShortCode(),
                    baseUrl + "/" + saved.getShortCode());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Please try again");
        }
    }



    public String uniqueCode(){
        String code = shortCodeGenerator.generator();
        int count = 0;
        while(urlRepository.existsByShortCode(code)) {
            code = shortCodeGenerator.generator();
            count++;
            if(count >= 5){
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not generate code try again later");
            }
        }
        return code;
    }

}
