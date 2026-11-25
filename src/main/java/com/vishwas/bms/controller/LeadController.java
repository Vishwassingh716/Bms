package com.vishwas.bms.controller;


import com.vishwas.bms.dto.LeadCreateRequest;
import com.vishwas.bms.entity.Leads;
import com.vishwas.bms.service.LeadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping("/create")
    public ResponseEntity<Leads> createLead(
            @Valid @RequestBody LeadCreateRequest request) {

        Leads lead = leadService.createLead(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

}
