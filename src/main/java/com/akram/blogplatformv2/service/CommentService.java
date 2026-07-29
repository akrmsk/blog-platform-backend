package com.akram.blogplatformv2.service;

import com.akram.blogplatformv2.dtos.commentDtos.CommentRequestDto;
import com.akram.blogplatformv2.dtos.commentDtos.CommentResponseDto;
import com.akram.blogplatformv2.dtos.commentDtos.CommentUpdateRequestDto;
import com.akram.blogplatformv2.entities.Comment;
import com.akram.blogplatformv2.entities.Post;
import com.akram.blogplatformv2.entities.User;
import com.akram.blogplatformv2.enums.Role;
import com.akram.blogplatformv2.repository.CommentRepository;
import com.akram.blogplatformv2.repository.PostRepository;
import com.akram.blogplatformv2.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository, UserRepository userRepository, ModelMapper modelMapper) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    public CommentResponseDto createComment(Long postId, CommentRequestDto commentRequestDto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));

        User currentUser = getCurrentUser();

        Comment comment = new Comment();
        comment.setContent(commentRequestDto.getContent());
        comment.setUser(currentUser);
        comment.setPost(post);

        Comment savedComment = commentRepository.save(comment);
        return modelMapper.map(savedComment, CommentResponseDto.class);
    }

    public List<CommentResponseDto> getCommentsByPostId(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        List<CommentResponseDto> commentResponseDtos = comments
                .stream()
                .map(comment -> modelMapper.map(comment, CommentResponseDto.class))
                .toList();
        return commentResponseDtos;
    }

    public CommentResponseDto updateCommentById(Long id, CommentUpdateRequestDto commentUpdateRequestDto) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + id));

        User currentUser = getCurrentUser();

        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to update this comment.");
        }

        if (commentUpdateRequestDto.getContent() != null) {
            comment.setContent(commentUpdateRequestDto.getContent());
        }

        Comment savedComment = commentRepository.save(comment);
        return modelMapper.map(savedComment, CommentResponseDto.class);
    }

    public CommentResponseDto deleteCommentById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + id));

        User currentUser = getCurrentUser();

        if (!comment.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("You are not allowed to delete this comment.");
        }

        commentRepository.deleteById(id);
        return modelMapper.map(comment, CommentResponseDto.class);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new EntityNotFoundException("User not found");
        }

        return user;
    }
}
