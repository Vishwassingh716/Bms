package com.vishwas.bms.service;


import com.vishwas.bms.dto.EmployeeResponse;
import com.vishwas.bms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(employee -> new EmployeeResponse(
                        employee.getName(),
                        employee.getEmailId(),
                        employee.getDesignation(),
                        employee.getJoiningDate()
                ))
                .toList();
    }
}
