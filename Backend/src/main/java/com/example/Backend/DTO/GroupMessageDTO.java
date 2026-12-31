package com.example.Backend.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMessageDTO {
        private Long senderId;
        private Long groupId;
        private String content;
    }

