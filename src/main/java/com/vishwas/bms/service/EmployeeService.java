package com.vishwas.bms.service;


import com.vishwas.bms.dto.EmployeeResponse;
import com.vishwas.bms.entity.Employee;
import com.vishwas.bms.entity.User;
import com.vishwas.bms.repository.EmployeeRepository;
import com.vishwas.bms.types.EmployeeStatusType;
import com.vishwas.bms.types.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(employee -> new EmployeeResponse(
                        employee.getId(),
                        employee.getName(),
                        employee.getEmailId(),
                        employee.getStatus(),
                        employee.getDesignation(),
                        employee.getJoiningDate()
                ))
                .toList();
    }


    public Employee getCurrentEmployee() {

        UUID userId = (UUID) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }




}
