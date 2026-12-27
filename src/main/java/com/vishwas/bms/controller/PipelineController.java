package com.vishwas.bms.controller;


import com.vishwas.bms.dto.*;
import com.vishwas.bms.entity.Category;
import com.vishwas.bms.entity.Pipeline;
import com.vishwas.bms.entity.PipelineAccessGrant;
import com.vishwas.bms.entity.Stages;
import com.vishwas.bms.service.CategoryService;
import com.vishwas.bms.service.PipelineService;
import com.vishwas.bms.service.StageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PipelineController {


    private final PipelineService pipelineService;
    private final StageService stageService;
    private final CategoryService categoryService;



    @PostMapping("/createpipeline")
    public ResponseEntity<String> createPipeline(
            @RequestBody PipelineRequest request) {

        pipelineService.createPipeline(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Pipeline created successfully");
    }

    @PostMapping("/createStage")
    public ResponseEntity<String> createStage(
            @RequestBody StageRequest request) {

        stageService.createStage(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Stage created successfully");
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategory(){
        return ResponseEntity.ok(categoryService.getAll());
    }


    @GetMapping("/allpipelines")
    public ResponseEntity<List<Pipeline>> getAllPipelines() {
        return ResponseEntity.ok(pipelineService.getAll());
    }

    @GetMapping("/{pipelineId}/stages")
    public ResponseEntity<List<Stages>> getStages(
            @PathVariable UUID pipelineId) {

        return ResponseEntity.ok(
                stageService.getStagesByPipeline(pipelineId)
        );
    }



    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @PostMapping("/pipeline/grant-access")
    public PipelineAccessGrant grantOwnerPipelineAccess(
            @Valid @RequestBody PipelineAccessGrantRequest request
    ) {
        return pipelineService.grantOwnerPipelineAccess(
                request
        );
    }


    @DeleteMapping("/pipeline/access-revoke/{ownerId}/{givenToEmployeeId}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public void revokeOwnerPipelineAccess(
            @PathVariable UUID ownerId,
            @PathVariable UUID givenToEmployeeId
    ) {
        pipelineService.revokeOwnerPipelineAccess(
                ownerId,
                givenToEmployeeId
        );
    }


    @GetMapping("/pipeline/access-grants/{ownerId}")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public List<PipelineAccessGrantResponse> getOwnerPipelineAccessGrants(
            @PathVariable UUID ownerId
    ) {
        return pipelineService.getOwnerPipelineAccessGrants(
                ownerId
        );
    }
}
