package com.vishwas.bms.service;


import com.vishwas.bms.dto.LeadCreateRequest;
import com.vishwas.bms.entity.Contacts;
import com.vishwas.bms.entity.Employee;
import com.vishwas.bms.entity.Leads;
import com.vishwas.bms.repository.ContactRepository;
import com.vishwas.bms.repository.EmployeeRepository;
import com.vishwas.bms.repository.LeadRepository;
import com.vishwas.bms.types.ContactType;
import com.vishwas.bms.types.LeadVisibilityType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;

    private final EmployeeRepository employeeRepository;

    private final ContactRepository contactRepository;

    public Employee getCurrentEmployee() {

        UUID userId = (UUID) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public Leads createLead(LeadCreateRequest request) {

        UUID employeeId = getCurrentEmployee().getId();

        Leads lead = Leads.builder()
                .name(request.getName())
                .createdBy(employeeId)
                .ownerId(employeeId)
                .phoneNumber(request.getPhoneNumber())
                .instagramId(request.getInstagramId())
                .emailId(request.getEmailId())
                .linkedinId(request.getLinkedinId())
                .twitterId(request.getTwitterId())
                .address(request.getAddress())
                .notes(request.getNotes())
                .visibility(
                        request.getVisibility() != null
                                ? request.getVisibility()
                                : LeadVisibilityType.PUBLIC
                )
                .rating(request.getRating())
                .customFields(request.getCustomFields())
                .build();


        Contacts contact = Contacts.builder()
                .createdBy(employeeId)
                .firstName(request.getName())
                .instagramId(request.getInstagramId())
                .emailId(request.getEmailId())
                .phoneNumber(request.getPhoneNumber())
                .linkedinId(request.getLinkedinId())
                .twitterId(request.getTwitterId())
                .address(request.getAddress())
                .type(ContactType.LEAD)
                .notes(request.getNotes()).build();

        contactRepository.save(contact);

        return leadRepository.save(lead);
    }

}
