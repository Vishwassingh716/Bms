package com.vishwas.bms.dto.response;


import com.vishwas.bms.types.ActivityStatusType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityCardResponse {

    private UUID id;
    private String activityTypeName;
    private LocalDateTime assignAt;
    private String icon;
    private ActivityStatusType activityStatus;
}
