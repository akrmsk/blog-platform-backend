package com.akram.blogplatformv2.dtos.postDtos;

import com.akram.blogplatformv2.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostUpdateRequestDto {
    private String title;
    private String content;
    private Long categoryId;
    private Status status;
}
