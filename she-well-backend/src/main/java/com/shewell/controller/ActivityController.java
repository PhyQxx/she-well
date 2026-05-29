package com.shewell.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shewell.dto.PaginatedResult;
import com.shewell.entity.Activity;
import com.shewell.entity.ActivityRegistration;
import com.shewell.exception.BusinessException;
import com.shewell.service.ActivityService;
import com.shewell.service.ActivityRegistrationService;
import com.shewell.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityRegistrationService registrationService;

    @GetMapping("/list")
    public Result<PaginatedResult<Activity>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        var wrapper = activityService.lambdaQuery()
            .eq(Activity::getStatus, "active")
            .orderByDesc(Activity::getCreateTime);
        Page<Activity> result = activityService.page(new Page<>(page, size), wrapper);
        return Result.ok(new PaginatedResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/{id}")
    public Result<Activity> get(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        return activity != null ? Result.ok(activity) : Result.fail("活动不存在");
    }

    // ===== 管理端活动 CRUD =====
    @PostMapping
    public Result<Activity> create(@RequestBody Activity activity) {
        activity.setCreateTime(java.time.LocalDateTime.now());
        activity.setStatus("active");
        if (activity.getParticipantCount() == null) activity.setParticipantCount(0);
        activityService.save(activity);
        return Result.ok(activity);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateById(activity);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.ok();
    }

    // ===== 活动报名 =====
    @PostMapping("/{id}/register")
    public Result<Void> register(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Activity activity = activityService.getById(id);
        if (activity == null) return Result.fail("活动不存在");
        if (!"active".equals(activity.getStatus())) return Result.fail("活动已结束");

        ActivityRegistration existing = registrationService.lambdaQuery()
            .eq(ActivityRegistration::getUserId, userId)
            .eq(ActivityRegistration::getActivityId, id)
            .one();
        if (existing != null) throw new BusinessException("已报名");

        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0
            && activity.getParticipantCount() != null
            && activity.getParticipantCount() >= activity.getMaxParticipants()) {
            return Result.fail("名额已满");
        }

        ActivityRegistration reg = new ActivityRegistration();
        reg.setUserId(userId);
        reg.setActivityId(id);
        reg.setStatus("registered");
        reg.setRegisterTime(LocalDateTime.now());
        reg.setCreateTime(LocalDateTime.now());
        registrationService.save(reg);

        activityService.lambdaUpdate()
            .setSql("participant_count = COALESCE(participant_count,0) + 1")
            .eq(Activity::getId, id)
            .update();
        return Result.ok();
    }

    @DeleteMapping("/{id}/register")
    public Result<Void> cancelRegistration(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ActivityRegistration reg = registrationService.lambdaQuery()
            .eq(ActivityRegistration::getUserId, userId)
            .eq(ActivityRegistration::getActivityId, id)
            .one();
        if (reg == null) return Result.fail("未报名");
        registrationService.removeById(reg.getId());
        activityService.lambdaUpdate()
            .setSql("participant_count = GREATEST(COALESCE(participant_count,0) - 1, 0)")
            .eq(Activity::getId, id)
            .update();
        return Result.ok();
    }

    @GetMapping("/{id}/registration")
    public Result<Map<String, Object>> getRegistrationStatus(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ActivityRegistration reg = registrationService.lambdaQuery()
            .eq(ActivityRegistration::getUserId, userId)
            .eq(ActivityRegistration::getActivityId, id)
            .one();
        return Result.ok(Map.of("registered", reg != null));
    }

    @GetMapping("/my")
    public Result<List<Activity>> getMyActivities(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ActivityRegistration> regs = registrationService.lambdaQuery()
            .eq(ActivityRegistration::getUserId, userId)
            .list();
        if (regs.isEmpty()) return Result.ok(List.of());
        List<Long> activityIds = regs.stream().map(ActivityRegistration::getActivityId).toList();
        return Result.ok(activityService.lambdaQuery().in(Activity::getId, activityIds).list());
    }
}
