package com.vishwas.bms.service;


import com.vishwas.bms.dto.StageRequest;
import com.vishwas.bms.entity.Pipeline;
import com.vishwas.bms.entity.Stages;
import com.vishwas.bms.repository.PipelineRepository;
import com.vishwas.bms.repository.StageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StageService {

    private final PipelineRepository pipelineRepository;
    private final StageRepository stageRepository;

    public Stages createStage(StageRequest request){

        Stages stage = Stages.builder()
                .position(request.getPosition())
                .pipelineId(request.getPipelineId())
                .name(request.getName())
                .build();

        return stageRepository.save(stage);

    }

    public List<Stages> getStagesByPipeline(UUID pipelineId) {
        return stageRepository
                .findByPipelineIdOrderByPositionAsc(pipelineId);
    }

}
