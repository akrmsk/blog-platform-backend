package com.akram.blogplatformv2.controller;

import com.akram.blogplatformv2.dtos.postDtos.PostRequestDto;
import com.akram.blogplatformv2.dtos.postDtos.PostResponseDto;
import com.akram.blogplatformv2.dtos.postDtos.PostUpdateRequestDto;
import com.akram.blogplatformv2.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/posts")
    public ResponseEntity<List<PostResponseDto>> getAllPosts(){
        return new ResponseEntity<>(postService.getAllPosts(), HttpStatus.OK);
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<PostResponseDto> getPostById(@PathVariable Long id){
        return new ResponseEntity<>(postService.getPostById(id),HttpStatus.OK);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/posts/{id}")
    public ResponseEntity<PostResponseDto> deletePostById(@PathVariable Long id){
        return new ResponseEntity<>(postService.deletePostById(id),HttpStatus.OK);
    }

    @PostMapping("/posts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PostResponseDto> createPost(@RequestBody PostRequestDto postRequestDto){
        return new ResponseEntity<>(postService.createPost(postRequestDto),HttpStatus.CREATED);
    }

    @PutMapping("/posts/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PostResponseDto> updatePostById(@RequestBody PostUpdateRequestDto postUpdateRequestDto,@PathVariable Long id){
        return new ResponseEntity<>(postService.updatePostById(postUpdateRequestDto,id),HttpStatus.OK);
    }
}
