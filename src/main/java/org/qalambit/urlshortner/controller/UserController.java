package org.qalambit.urlshortner.controller;

import lombok.RequiredArgsConstructor;
import org.qalambit.urlshortner.dto.UserResponse;
import org.qalambit.urlshortner.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.FOUND)
    public UserResponse whoami(@AuthenticationPrincipal Jwt jwt){
        return userService.whoami(jwt);
    }




}
