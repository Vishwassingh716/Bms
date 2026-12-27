package com.vishwas.bms.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StageRequest {

    private UUID pipelineId;
    private String name;
    private Integer position;
}
