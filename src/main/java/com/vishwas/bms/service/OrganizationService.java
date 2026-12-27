package com.vishwas.bms.service;


import com.vishwas.bms.dto.Organizationcreaterequest;
import com.vishwas.bms.entity.Category;
import com.vishwas.bms.entity.Organization;
import com.vishwas.bms.repository.CategoryRepository;
import com.vishwas.bms.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final CategoryRepository categoryRepository;

    public void createOrganization(Organizationcreaterequest request){
        Category category = null;
        if(!categoryRepository.existsByName(request.getCategoryName())){
            category = Category.builder()
                    .name(request.getCategoryName())
                    .build();
            categoryRepository.save(category);
        }
        else{
            category = categoryRepository.findByName(request.getCategoryName()).orElseThrow(()-> new RuntimeException("Category Not Found"));
        }
        Organization organization = Organization.builder()
                .name(request.getName())
                .phoneNumber(request.getPhoneNumber())
                .emailId(request.getEmailId())
                .address(request.getAddress())
                .categoryName(request.getCategoryName())
                .build();

        organizationRepository.save(organization);

    }

    public List<Organization> getAll(){

        return organizationRepository.findAll();
    }
}
