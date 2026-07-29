package com.akram.blogplatformv2.service;

import com.akram.blogplatformv2.dtos.postDtos.PostRequestDto;
import com.akram.blogplatformv2.dtos.postDtos.PostResponseDto;
import com.akram.blogplatformv2.dtos.postDtos.PostUpdateRequestDto;
import com.akram.blogplatformv2.entities.Category;
import com.akram.blogplatformv2.entities.Post;
import com.akram.blogplatformv2.entities.User;
import com.akram.blogplatformv2.repository.CategoryRepository;
import com.akram.blogplatformv2.repository.PostRepository;
import com.akram.blogplatformv2.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private final PostRepository repository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    public PostService(PostRepository repository, CategoryRepository categoryRepository, ModelMapper modelMapper, UserRepository userRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
    }


    public List<PostResponseDto> getAllPosts() {
        List<Post> posts = repository.findAll();
        List<PostResponseDto> postResponseDtos = posts
                .stream()
                .map(post -> modelMapper.map(post, PostResponseDto.class))
                .toList();
        return postResponseDtos;
    }

    public PostResponseDto getPostById(Long id) {
        Post post=repository.findById(id).orElseThrow(()-> new EntityNotFoundException("Post not found with id: "+id));
        return modelMapper.map(post,PostResponseDto.class);
    }

    public PostResponseDto deletePostById(Long id) {
        User currentUser = getCurrentUser();
        Post post=repository.findById(id).orElseThrow(()-> new EntityNotFoundException("Post not found with id: "+id));


        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not allowed to delete this post.");
        }

        repository.deleteById(id);
        return modelMapper.map(post,PostResponseDto.class);
    }

    public PostResponseDto createPost(PostRequestDto postRequestDto) {
        Post createPost=new Post();

        createPost.setTitle(postRequestDto.getTitle());
        createPost.setContent(postRequestDto.getContent());
        createPost.setCreatedAt(LocalDateTime.now());

        Category category=categoryRepository.findById(postRequestDto.getCategoryId())
                .orElseThrow(()->new EntityNotFoundException("Category not found "));

        createPost.setCategory(category);

        User author = getCurrentUser();
        createPost.setAuthor(author);
        Post savedPost=repository.save(createPost);

        return modelMapper.map(savedPost, PostResponseDto.class);
    }

    public PostResponseDto updatePostById(PostUpdateRequestDto postUpdateRequestDto, Long id) {
        Post post = repository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("Post not found to update with id:"+id));
        User currentUser = getCurrentUser();

        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not allowed to update this post.");
        }
        if (postUpdateRequestDto.getTitle() != null) {
            post.setTitle(postUpdateRequestDto.getTitle());
        }
        if (postUpdateRequestDto.getContent() != null) {
            post.setContent(postUpdateRequestDto.getContent());
        }
        if (postUpdateRequestDto.getStatus() != null) {
            post.setStatus(postUpdateRequestDto.getStatus());
        }
        if (postUpdateRequestDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(postUpdateRequestDto.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found"));
            post.setCategory(category);
        }
        Post savedPost=repository.save(post);
        return modelMapper.map(savedPost, PostResponseDto.class);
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
