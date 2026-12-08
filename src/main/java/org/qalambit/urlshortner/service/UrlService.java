package org.qalambit.urlshortner.service;

import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UserResponse;
import org.qalambit.urlshortner.entity.Urls;
import org.qalambit.urlshortner.entity.User;
import org.qalambit.urlshortner.repository.UrlRepository;
import org.qalambit.urlshortner.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;

    public void shortCodeGenerator(Long id ,String url){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized user"));
        
    }

}
