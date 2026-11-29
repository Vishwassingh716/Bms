package com.vishwas.bms.controller;


import com.vishwas.bms.dto.EmployeeResponse;
import com.vishwas.bms.dto.UserResponse;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.service.EmployeeService;
import com.vishwas.bms.service.UserService;
import lombok.AllArgsConstructor;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EmployeeService employeeService;


//    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @GetMapping("/employee")
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }




    @GetMapping("/all")
    public Page<UserResponse> getUsers(
            @AuthenticationPrincipal UUID userId,
            @PageableDefault(
                    size = 25,
                    sort = "username",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return userService.getUsersForAuthenticatedUser(
                userId,
                pageable
        );
    }
}
