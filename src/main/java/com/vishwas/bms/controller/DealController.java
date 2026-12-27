package com.vishwas.bms.controller;

import com.vishwas.bms.dto.DealCreateRequest;
import com.vishwas.bms.dto.response.DealDetailResponse;
import com.vishwas.bms.dto.response.PipelineBoardResponse;
import com.vishwas.bms.entity.Deals;
import com.vishwas.bms.service.DealService;
import com.vishwas.bms.service.PipelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@RestController
@RequestMapping("/deals")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;
    private final PipelineService pipelineService;

    @PostMapping("/create")
    public ResponseEntity<Deals> createLead(
            @Valid @RequestBody DealCreateRequest request) {

        Deals deal = dealService.createDeal(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(deal);
    }
    @GetMapping("/pipeline/{pipelineId}")
    public ResponseEntity<PipelineBoardResponse> getPipelineBoard(
            @PathVariable UUID pipelineId) {

        PipelineBoardResponse response =
                pipelineService.getPipelineBoard(pipelineId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{dealId}")
    public ResponseEntity<Deals> patchDeal(
            @PathVariable UUID dealId,
            @RequestBody JsonNode request
    ) {

        Deals updatedDeal = dealService.patchDeal(
                dealId,
                request
        );

        return ResponseEntity.ok(updatedDeal);
    }



    @GetMapping("/{dealId}")
    public ResponseEntity<DealDetailResponse> getDealDetail(
            @PathVariable UUID dealId
    ) {
        return ResponseEntity.ok(
                dealService.getDealDetail(dealId)
        );
    }
}
