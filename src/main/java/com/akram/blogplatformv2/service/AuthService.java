package com.akram.blogplatformv2.service;

import com.akram.blogplatformv2.dtos.LoginDto;
import com.akram.blogplatformv2.dtos.LoginResponseDto;
import com.akram.blogplatformv2.dtos.SignUpDto;
import com.akram.blogplatformv2.entities.User;
import com.akram.blogplatformv2.enums.Role;
import com.akram.blogplatformv2.repository.UserRepository;
import com.akram.blogplatformv2.securityConfig.JwtService;
import com.akram.blogplatformv2.securityConfig.MyUserDetails;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, ModelMapper modelMapper, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public SignUpDto register(SignUpDto signUpDto) {
        User user=repository.findByEmail(signUpDto.getEmail());
        if(user!=null){
            throw new EntityNotFoundException("User already found with email: "+signUpDto.getEmail()+". You have to Login.");
        }
        User signUpUser=modelMapper.map(signUpDto, User.class);
        signUpUser.setName(signUpDto.getName());
        signUpUser.setEmail(signUpDto.getEmail());
        signUpUser.setPassword(passwordEncoder.encode(signUpDto.getPassword()));
        signUpUser.setRole(Role.USER);
        User savedUser=repository.save(signUpUser);
        return modelMapper.map(savedUser, SignUpDto.class);
    }

    public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication= authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(),loginDto.getPassword())
        );
        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        String accessToken= jwtService.generateAccessToken(user);
        String refreshToken=jwtService.generateRefreshToken(user);
        return new LoginResponseDto(loginDto.getEmail(),accessToken,refreshToken);
    }

    public LoginResponseDto refreshToken(String refreshToken) {
        String email=jwtService.extractUsernameFromToken(refreshToken);
        User user=repository.findByEmail(email);
        String accessToken= jwtService.generateAccessToken(user);
        return new LoginResponseDto(user.getEmail(), accessToken,refreshToken);
    }
}
