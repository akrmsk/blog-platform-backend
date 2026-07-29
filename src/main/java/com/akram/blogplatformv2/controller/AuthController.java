package com.akram.blogplatformv2.controller;

import com.akram.blogplatformv2.dtos.LoginDto;
import com.akram.blogplatformv2.dtos.LoginResponseDto;
import com.akram.blogplatformv2.dtos.SignUpDto;
import com.akram.blogplatformv2.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Array;
import java.util.Arrays;

@RestController
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping(path = "/register")
    public ResponseEntity<SignUpDto> register(@RequestBody SignUpDto signUpDto){
        return new ResponseEntity<>(service.register(signUpDto), HttpStatus.CREATED);
    }

    @PostMapping(path = "/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginDto loginDto, HttpServletResponse response){
        LoginResponseDto loginResponseDto=service.login(loginDto);
        String refreshToken=loginResponseDto.getRefreshToken();
        Cookie refreshTokenCookie=new Cookie("refreshToken",refreshToken);
        refreshTokenCookie.setHttpOnly(true);
        response.addCookie(refreshTokenCookie);
        return new ResponseEntity<>(loginResponseDto,HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request){
        String refreshToken=Arrays.stream(request
                .getCookies())
                .filter(cookie->"refreshToken".equals(cookie.getName()))
                .findFirst()
                .map(cookie -> cookie.getValue())
                .orElseThrow(()->new AuthenticationServiceException("refresh token not found!") {
                });
        LoginResponseDto loginResponseDto=service.refreshToken(refreshToken);
        return ResponseEntity.ok(loginResponseDto);

    }
}
