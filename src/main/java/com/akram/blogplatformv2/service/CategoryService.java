package com.akram.blogplatformv2.service;

import com.akram.blogplatformv2.dtos.categoryDtos.CategoryRequestDto;
import com.akram.blogplatformv2.dtos.categoryDtos.CategoryResponseDto;
import com.akram.blogplatformv2.dtos.categoryDtos.CategoryUpdateRequestDto;
import com.akram.blogplatformv2.entities.Category;
import com.akram.blogplatformv2.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    public CategoryService(CategoryRepository categoryRepository, ModelMapper modelMapper) {
        this.categoryRepository = categoryRepository;
        this.modelMapper = modelMapper;
    }

    public List<CategoryResponseDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryResponseDto> categoryResponseDtos = categories
                .stream()
                .map(category -> modelMapper.map(category, CategoryResponseDto.class))
                .toList();
        return categoryResponseDtos;
    }

    public CategoryResponseDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
        return modelMapper.map(category, CategoryResponseDto.class);
    }

    public CategoryResponseDto createCategory(CategoryRequestDto categoryRequestDto) {
        Category category = new Category();
        category.setName(categoryRequestDto.getName());
        category.setDescription(categoryRequestDto.getDescription());

        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryResponseDto.class);
    }

    public CategoryResponseDto updateCategoryById(CategoryUpdateRequestDto categoryUpdateRequestDto, Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));

        if (categoryUpdateRequestDto.getName() != null) {
            category.setName(categoryUpdateRequestDto.getName());
        }
        if (categoryUpdateRequestDto.getDescription() != null) {
            category.setDescription(categoryUpdateRequestDto.getDescription());
        }

        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryResponseDto.class);
    }

    public CategoryResponseDto deleteCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
        categoryRepository.deleteById(id);
        return modelMapper.map(category, CategoryResponseDto.class);
    }
}
