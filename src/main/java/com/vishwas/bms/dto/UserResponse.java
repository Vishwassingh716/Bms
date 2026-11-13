package com.vishwas.bms.dto;

import com.vishwas.bms.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserResponse {

    private String username;
    private boolean enabled;
    private LocalDate createdAt;
    private List<String> roles;
}
