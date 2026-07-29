package com.akram.blogplatformv2.service;

import com.akram.blogplatformv2.dtos.UserDto;
import com.akram.blogplatformv2.dtos.UserUpdateDto;
import com.akram.blogplatformv2.entities.User;
import com.akram.blogplatformv2.modelMapper.MapperConfig;
import com.akram.blogplatformv2.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;
    private final ModelMapper modelMapper;

    public UserService(UserRepository repository, ModelMapper modelMapper) {
        this.repository = repository;
        this.modelMapper = modelMapper;
    }

    public List<UserDto> getAllUsers() {
        System.out.println("SERVICE HIT");
        List<User> users = repository.findAll();

        List<UserDto> userDtos = users.stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .toList();
        return userDtos;
    }

    public UserDto getUserbyId(Long id) {
        User user=repository.findById(id).orElseThrow(()->new EntityNotFoundException("User not found with id: "+id));
        return modelMapper.map(user, UserDto.class);
    }

    public UserDto deleteUserById(Long id) {
        User user=repository.findById(id).orElseThrow(()->new EntityNotFoundException("User not found with id: "+id));
        repository.deleteById(id);
        return modelMapper.map(user, UserDto.class);
    }

    public UserDto updateUserById(Long id, UserUpdateDto updateDto) {
        User user=repository.findById(id).orElseThrow(()->new EntityNotFoundException("User not found with id: "+id));
        user.setName(updateDto.getName());
        user.setEmail(updateDto.getEmail());
        user.setPassword(updateDto.getPassword());
        repository.save(user);
        return modelMapper.map(user,UserDto.class);
    }
}
