package com.shewell.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shewell.dto.PaginatedResult;
import com.shewell.entity.CommunityPost;
import com.shewell.entity.CommunityComment;
import com.shewell.entity.CommunityTopic;
import com.shewell.entity.PostLike;
import com.shewell.entity.PostCollect;
import com.shewell.entity.PostReport;
import com.shewell.service.*;
import com.shewell.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityTopicService topicService;
    private final CommunityPostService postService;
    private final CommunityCommentService commentService;
    private final PostLikeService postLikeService;
    private final PostCollectService postCollectService;
    private final PostReportService postReportService;

    // ===== 话题广场 =====
    @GetMapping("/topics")
    public Result<List<CommunityTopic>> getTopics() {
        return Result.ok(topicService.lambdaQuery()
            .eq(CommunityTopic::getStatus, 1)
            .orderByDesc(CommunityTopic::getSortOrder).list());
    }

    // ===== 姐妹圈帖子 =====
    @PostMapping("/post")
    public Result<CommunityPost> createPost(@RequestBody CommunityPost post, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(postService.createPost(userId, post));
    }

    @GetMapping("/posts")
    public Result<PaginatedResult<CommunityPost>> getPosts(
            @RequestParam(required = false) Long topicId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        var wrapper = postService.lambdaQuery()
            .eq(topicId != null, CommunityPost::getTopicId, topicId)
            .eq(CommunityPost::getStatus, 1)
            .orderByDesc(CommunityPost::getCreateTime);
        Page<CommunityPost> result = postService.page(new Page<>(page, size), wrapper);
        return Result.ok(new PaginatedResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/post/{id}")
    public Result<CommunityPost> getPost(@PathVariable Long id) {
        CommunityPost post = postService.getById(id);
        return Result.ok(post);
    }

    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        CommunityPost post = postService.getById(id);
        if (post == null) return Result.fail("帖子不存在");
        if (!post.getUserId().equals(userId)) return Result.fail("无权删除");
        post.setStatus(2);
        postService.updateById(post);
        return Result.ok();
    }

    @PostMapping("/post/{id}/like")
    public Result<Void> likePost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        postService.likePost(userId, id);
        return Result.ok();
    }

    @PostMapping("/post/{id}/collect")
    public Result<Void> collectPost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        postService.collectPost(userId, id);
        return Result.ok();
    }

    @DeleteMapping("/post/{id}/like")
    public Result<Void> unlikePost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        postService.unlikePost(userId, id);
        return Result.ok();
    }

    @DeleteMapping("/post/{id}/collect")
    public Result<Void> uncollectPost(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        postService.uncollectPost(userId, id);
        return Result.ok();
    }

    @PostMapping("/post/{id}/report")
    public Result<Void> reportPost(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PostReport report = new PostReport();
        report.setUserId(userId);
        report.setPostId(id);
        report.setReason(body.getOrDefault("reason", ""));
        report.setStatus("pending");
        report.setCreateTime(LocalDateTime.now());
        postReportService.save(report);
        return Result.ok();
    }

    // ===== 评论 =====
    @PostMapping("/comment")
    public Result<CommunityComment> addComment(@RequestBody CommunityComment comment, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        comment.setUserId(userId);
        comment.setStatus(1);
        comment.setLikeCount(0);
        comment.setReplyCount(0);
        if (comment.getParentId() == null) comment.setParentId(0L);
        comment.setCreateTime(LocalDateTime.now());
        commentService.save(comment);
        postService.lambdaUpdate()
            .setSql("comment_count = COALESCE(comment_count,0) + 1")
            .eq(CommunityPost::getId, comment.getPostId()).update();
        return Result.ok(comment);
    }

    @GetMapping("/comments")
    public Result<List<CommunityComment>> getComments(@RequestParam Long postId) {
        return Result.ok(commentService.lambdaQuery()
            .eq(CommunityComment::getPostId, postId)
            .eq(CommunityComment::getStatus, 1)
            .orderByAsc(CommunityComment::getCreateTime).list());
    }
}
