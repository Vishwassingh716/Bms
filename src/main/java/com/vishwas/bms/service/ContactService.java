package com.vishwas.bms.service;


import com.vishwas.bms.dto.ContactCreateRequest;
import com.vishwas.bms.entity.Contacts;
import com.vishwas.bms.entity.Employee;
import com.vishwas.bms.repository.ContactRepository;
import com.vishwas.bms.repository.EmployeeRepository;


import com.vishwas.bms.types.ContactType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContactService {


    private final ContactRepository contactRepository;
    private final EmployeeRepository employeeRepository;



    public void createContact(ContactCreateRequest request){

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        UUID userId = UUID.fromString(authentication.getName());

        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));


        Contacts contact = Contacts.builder()
                .createdBy(employee.getId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .companyName(request.getCompanyName())
                .designation(request.getDesignation())
                .instagramId(request.getInstagramId())
                .emailId(request.getEmailId())
                .phoneNumber(request.getPhoneNumber())
                .linkedinId(request.getLinkedinId())
                .twitterId(request.getTwitterId())
                .address(request.getAddress())
                .type(request.getType())
                .notes(request.getNotes()).build();

        contactRepository.save(contact);
    }


    @Transactional(readOnly = true)
    public Page<Contacts> getAllContacts(Pageable pageable) {
        return contactRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Contacts getContact(UUID id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Contact not found"
                ));
    }


    public Contacts patchContact(UUID id, JsonNode request) {

        Contacts contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Contact not found"
                ));

        if (request.has("firstName"))
            contact.setFirstName(getNullableText(request, "firstName"));

        if (request.has("lastName"))
            contact.setLastName(getNullableText(request, "lastName"));

        if (request.has("companyName"))
            contact.setCompanyName(getNullableText(request, "companyName"));

        if (request.has("designation"))
            contact.setDesignation(getNullableText(request, "designation"));

        if (request.has("emailId"))
            contact.setEmailId(getNullableText(request, "emailId"));

        if (request.has("phoneNumber"))
            contact.setPhoneNumber(getNullableText(request, "phoneNumber"));

        if (request.has("instagramId"))
            contact.setInstagramId(getNullableText(request, "instagramId"));

        if (request.has("linkedinId"))
            contact.setLinkedinId(getNullableText(request, "linkedinId"));

        if (request.has("twitterId"))
            contact.setTwitterId(getNullableText(request, "twitterId"));

        if (request.has("address"))
            contact.setAddress(getNullableText(request, "address"));

        if (request.has("notes"))
            contact.setNotes(getNullableText(request, "notes"));

        if (request.has("type")) {

            if (request.get("type").isNull()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Contact type cannot be null"
                );
            }

            contact.setType(
                    ContactType.valueOf(request.get("type").asText())
            );
        }

        return contactRepository.save(contact);
    }

    private String getNullableText(JsonNode request, String field) {
        JsonNode value = request.get(field);

        if (value == null || value.isNull()) {
            return null;
        }

        return value.asText();
    }
}
