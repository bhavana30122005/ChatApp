// 2. MessageStatusDTO.java
package com.example.Backend.DTO;

import com.example.Backend.Model.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageStatusDTO {
    private Long messageId;
    private Status status;
    private Long senderId;
    private Long receiverId;
}