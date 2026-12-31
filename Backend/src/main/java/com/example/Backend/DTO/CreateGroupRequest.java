package com.example.Backend.DTO;
import lombok.Data;
import java.util.List;

@Data
public class CreateGroupRequest {
    private String name;
    private Long createdBy;
    private List<Long> memberIds; // optional
}
