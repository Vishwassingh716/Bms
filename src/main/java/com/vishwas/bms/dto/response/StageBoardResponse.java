package com.vishwas.bms.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageBoardResponse {

    private UUID stageId;
    private String stageName;
    private List<DealCardResponse> deals;
    private Integer position;
    private Integer totalDealCount;
    private Long totalDealAmount;
}
