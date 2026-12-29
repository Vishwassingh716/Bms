package com.vishwas.bms.controller;

import com.vishwas.bms.dto.ActivityCreateRequest;
import com.vishwas.bms.entity.Activity;
import com.vishwas.bms.service.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService activityService;

    @PostMapping
    public ResponseEntity<String> createActivity(
            @Valid @RequestBody ActivityCreateRequest request) {

        activityService.createActivity(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Activity created successfully");
    }

    @PatchMapping("/{activityId}")
    public ResponseEntity<Activity> patchActivity(
            @PathVariable UUID activityId,
            @RequestBody JsonNode request) {

        Activity updatedActivity =
                activityService.patchActivity(activityId, request);

        return ResponseEntity.ok(updatedActivity);
    }
}
