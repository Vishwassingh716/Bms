package com.vishwas.bms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PipelineBoardResponse {

    private UUID pipelineId;
    private String name;
    private UUID ownerId;
    private String ownerName;
    private String ownerRole;

    private Integer totalDealCount;
    private Long totalDealAmount;


    private UUID organizationId;
    private String organizationName;

    private List<StageBoardResponse> stage;


}
