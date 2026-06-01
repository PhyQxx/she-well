package com.shewell.controller;

import com.shewell.entity.AiModel;
import com.shewell.service.AiModelService;
import com.shewell.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ai-model")
@RequiredArgsConstructor
public class AdminAiModelController {

    private final AiModelService aiModelService;

    @GetMapping("/list")
    public Result<List<AiModel>> list() {
        return Result.ok(aiModelService.list());
    }

    @PostMapping
    public Result<Void> add(@RequestBody AiModel model) {
        aiModelService.save(model);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody AiModel model) {
        aiModelService.updateById(model);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        aiModelService.removeById(id);
        return Result.ok();
    }

    @PostMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        aiModelService.setDefaultModel(id);
        return Result.ok();
    }
}
