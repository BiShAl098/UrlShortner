package org.qalambit.urlshortner.service;

//import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UrlCodeResponseDto;
import org.qalambit.urlshortner.dto.UserResponse;
import org.qalambit.urlshortner.entity.Urls;
import org.qalambit.urlshortner.entity.User;
import org.qalambit.urlshortner.helper.ShortCodeGenerator;
import org.qalambit.urlshortner.repository.UrlRepository;
import org.qalambit.urlshortner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
        url.setHost(extractHost(clean));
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

    @Transactional
    public UrlCodeResponseDto getShortLink(Long userId, String link) {
        String clean = link.trim();
        validateUrl(clean);

        Urls url = urlRepository.findByRealUrlAndOwnerId(link, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));

        return urlToUrlCodeResponse(url);
    }

    @CacheEvict(value = "redirects", key = "#code")
    @Transactional
    public void delete(Long userId, String code) {
        Urls url = urlRepository.findByShortCodeAndOwnerId(code, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));
        urlRepository.delete(url);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "redirects", key= "#code")
    public String resolve(String code) {
        return urlRepository.findByShortCode(code)
                .map(Urls::getRealUrl)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Link not found"));
    }

//    @Transactional(readOnly = true)
//    public Page<UrlCodeResponseDto> listMine(Long userId, Pageable pageable) {
//        return urlRepository.findByOwnerId(userId, pageable)
//                .map(u -> new UrlCodeResponseDto(
//                        u.getRealUrl(),
//                        u.getShortCode(),
//                        baseUrl + "/" + u.getShortCode()));
//    }

    @Transactional(readOnly = true)
    public Page<UrlCodeResponseDto> listMine(Long userId, String host, Pageable pageable) {
        Page<Urls> page = (host == null || host.isBlank())
                ? urlRepository.findByOwnerId(userId, pageable)
                : urlRepository.searchByHost(userId, host.trim(), pageable);
        return page.map(this::urlToUrlCodeResponse);
    }




    private String extractHost(String raw) {
        String host = URI.create(raw).getHost().toLowerCase();
        return host.startsWith("www.") ? host.substring(4) : host;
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

    @CacheEvict(value = "redirects", key = "#oldCode")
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
