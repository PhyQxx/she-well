package com.shewell.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.AiModel;
import com.shewell.mapper.AiModelMapper;
import com.shewell.service.AiModelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiModelServiceImpl extends ServiceImpl<AiModelMapper, AiModel> implements AiModelService {

    @Override
    public AiModel getDefaultModel() {
        return this.getOne(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getIsDefault, 1)
                .eq(AiModel::getStatus, 1)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional
    public void setDefaultModel(Long id) {
        // 先取消所有默认
        this.update(new LambdaUpdateWrapper<AiModel>()
                .set(AiModel::getIsDefault, 0));
        
        // 设置指定模型为默认
        this.update(new LambdaUpdateWrapper<AiModel>()
                .eq(AiModel::getId, id)
                .set(AiModel::getIsDefault, 1));
    }

    @Override
    public List<AiModel> listActiveModels() {
        return this.list(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getStatus, 1)
                .orderByAsc(AiModel::getId));
    }
}
