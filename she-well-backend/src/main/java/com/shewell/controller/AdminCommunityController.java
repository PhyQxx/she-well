package com.shewell.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shewell.entity.CommunityPost;
import com.shewell.entity.CommunityComment;
import com.shewell.entity.PostAuditLog;
import com.shewell.entity.SensitiveWord;
import com.shewell.service.CommunityPostService;
import com.shewell.service.CommunityCommentService;
import com.shewell.service.PostAuditLogService;
import com.shewell.service.SensitiveWordService;
import com.shewell.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/community")
@RequiredArgsConstructor
public class AdminCommunityController {

    private final CommunityPostService postService;
    private final CommunityCommentService commentService;
    private final PostAuditLogService auditLogService;
    private final SensitiveWordService sensitiveWordService;

    // ===== 帖子管理 =====
    @GetMapping("/post/list")
    public Result<?> postList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        var query = postService.lambdaQuery();
        if (status != null && !status.isBlank()) {
            try { query.eq(CommunityPost::getStatus, Integer.parseInt(status)); } catch(Exception e) {}
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like(CommunityPost::getTitle, keyword);
        }
        query.orderByDesc(CommunityPost::getCreateTime);
        Page<CommunityPost> result = postService.page(new Page<>(page, pageSize), query);
        return Result.ok(Map.of(
            "list", result.getRecords(),
            "total", result.getTotal()
        ));
    }

    @PutMapping("/post/{id}/audit")
    public Result<Void> auditPost(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        String action = body.get("action");
        CommunityPost post = postService.getById(id);
        if (post == null) return Result.fail("帖子不存在");
        post.setStatus("approve".equals(action) ? 1 : 2);
        postService.updateById(post);
        Long adminId = (Long) request.getAttribute("adminId");
        PostAuditLog log = new PostAuditLog();
        log.setPostId(id);
        log.setAuditorId(adminId);
        log.setAction(action);
        log.setReason(body.getOrDefault("reason", ""));
        log.setCreateTime(LocalDateTime.now());
        auditLogService.save(log);
        return Result.ok();
    }

    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        CommunityPost post = postService.getById(id);
        if (post != null) {
            post.setStatus(-1);
            postService.updateById(post);
        }
        return Result.ok();
    }

    // ===== 评论管理 =====
    @GetMapping("/comment/list")
    public Result<?> commentList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword) {
        var query = commentService.lambdaQuery();
        if (keyword != null && !keyword.isBlank()) {
            query.like(CommunityComment::getContent, keyword);
        }
        query.orderByDesc(CommunityComment::getCreateTime);
        Page<CommunityComment> result = commentService.page(new Page<>(page, pageSize), query);
        return Result.ok(Map.of(
            "list", result.getRecords(),
            "total", result.getTotal()
        ));
    }

    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.removeById(id);
        return Result.ok();
    }

    // ===== 敏感词管理 =====
    @GetMapping("/sensitive-word/list")
    public Result<List<SensitiveWord>> sensitiveWordList() {
        return Result.ok(sensitiveWordService.lambdaQuery().orderByAsc(SensitiveWord::getId).list());
    }

    @PostMapping("/sensitive-word")
    public Result<SensitiveWord> addSensitiveWord(@RequestBody SensitiveWord word) {
        word.setStatus(1);
        word.setCreateTime(LocalDateTime.now());
        sensitiveWordService.save(word);
        return Result.ok(word);
    }

    @DeleteMapping("/sensitive-word/{id}")
    public Result<Void> deleteSensitiveWord(@PathVariable Long id) {
        sensitiveWordService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/sensitive-word/{id}/toggle")
    public Result<Void> toggleSensitiveWord(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        SensitiveWord word = sensitiveWordService.getById(id);
        if (word != null) {
            word.setStatus(body.getOrDefault("enabled", true) ? 1 : 0);
            sensitiveWordService.updateById(word);
        }
        return Result.ok();
    }
}
