
package com.vishwas.bms.dto.response;

import com.vishwas.bms.entity.Activity;
import com.vishwas.bms.entity.Deals;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DealDetailResponse {

    private Deals deal;

    private String pipelineName;

    private String organizationName;

    private String stageName;

    private List<Activity> activities;
}
