package com.shewell.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shewell.entity.AiModel;

import java.util.List;

public interface AiModelService extends IService<AiModel> {
    AiModel getDefaultModel();
    void setDefaultModel(Long id);
    List<AiModel> listActiveModels();
}
