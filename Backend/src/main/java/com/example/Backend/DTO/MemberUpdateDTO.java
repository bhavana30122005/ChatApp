// 3. MemberUpdateDTO.java (GroupMemberService se)
package com.example.Backend.DTO;

import com.example.Backend.Model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberUpdateDTO {
    private String action; // "ADD" ya "REMOVE"
    private User user;
}