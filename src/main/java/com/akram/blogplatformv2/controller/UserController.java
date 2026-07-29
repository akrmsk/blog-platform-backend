package com.akram.blogplatformv2.controller;

import com.akram.blogplatformv2.dtos.UserDto;
import com.akram.blogplatformv2.dtos.UserUpdateDto;
import com.akram.blogplatformv2.enums.Role;
import com.akram.blogplatformv2.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers(){
        System.out.println("CONTROLLER HIT");
        return new ResponseEntity<>(service.getAllUsers(), HttpStatus.OK);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserbyId(@PathVariable Long id){
        return new ResponseEntity<>(service.getUserbyId(id), HttpStatus.OK);
    }
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> deleteUserById(@PathVariable Long id){
        return new ResponseEntity<>(service.deleteUserById(id), HttpStatus.OK);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUserById(@PathVariable Long id, @RequestBody UserUpdateDto updateDto){
        return new ResponseEntity<>(service.updateUserById(id,updateDto), HttpStatus.OK);
    }
    @GetMapping(path = "/me")
    public String getHello(){
        return "hello";
    }
}
