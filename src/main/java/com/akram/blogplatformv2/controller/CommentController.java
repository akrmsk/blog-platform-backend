package com.akram.blogplatformv2.controller;

import com.akram.blogplatformv2.dtos.commentDtos.CommentRequestDto;
import com.akram.blogplatformv2.dtos.commentDtos.CommentResponseDto;
import com.akram.blogplatformv2.dtos.commentDtos.CommentUpdateRequestDto;
import com.akram.blogplatformv2.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<List<CommentResponseDto>> getCommentsByPostId(@PathVariable Long postId) {
        return new ResponseEntity<>(commentService.getCommentsByPostId(postId), HttpStatus.OK);
    }

    @PostMapping("/posts/{postId}/comments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponseDto> createComment(@PathVariable Long postId, @RequestBody CommentRequestDto commentRequestDto) {
        return new ResponseEntity<>(commentService.createComment(postId, commentRequestDto), HttpStatus.CREATED);
    }

    @PutMapping("/comments/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponseDto> updateCommentById(@PathVariable Long id, @RequestBody CommentUpdateRequestDto commentUpdateRequestDto) {
        return new ResponseEntity<>(commentService.updateCommentById(id, commentUpdateRequestDto), HttpStatus.OK);
    }

    @DeleteMapping("/comments/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponseDto> deleteCommentById(@PathVariable Long id) {
        return new ResponseEntity<>(commentService.deleteCommentById(id), HttpStatus.OK);
    }
}
