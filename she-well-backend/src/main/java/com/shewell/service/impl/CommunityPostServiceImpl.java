package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.CommunityPost;
import com.shewell.entity.PostLike;
import com.shewell.entity.PostCollect;
import com.shewell.exception.BusinessException;
import com.shewell.mapper.CommunityPostMapper;
import com.shewell.service.CommunityPostService;
import com.shewell.service.PostLikeService;
import com.shewell.service.PostCollectService;
import com.shewell.service.SensitiveWordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CommunityPostServiceImpl extends ServiceImpl<CommunityPostMapper, CommunityPost> implements CommunityPostService {

    @Autowired
    private PostLikeService postLikeService;

    @Autowired
    private PostCollectService postCollectService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Override
    public CommunityPost createPost(Long userId, CommunityPost post) {
        post.setUserId(userId);
        // 敏感词检查：命中则进入待审状态
        String text = (post.getTitle() != null ? post.getTitle() : "") + (post.getContent() != null ? post.getContent() : "");
        boolean hasSensitive = sensitiveWordService.containsSensitiveWord(text);
        post.setStatus(hasSensitive ? 0 : 1);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setCollectCount(0);
        post.setShareCount(0);
        post.setCreateTime(LocalDateTime.now());
        save(post);
        return post;
    }

    @Override
    public void likePost(Long userId, Long postId) {
        PostLike existing = postLikeService.lambdaQuery()
            .eq(PostLike::getUserId, userId)
            .eq(PostLike::getTargetType, "post")
            .eq(PostLike::getTargetId, postId)
            .one();
        if (existing != null) {
            throw new BusinessException("已点赞");
        }
        PostLike like = new PostLike();
        like.setUserId(userId);
        like.setTargetType("post");
        like.setTargetId(postId);
        like.setCreateTime(LocalDateTime.now());
        postLikeService.save(like);
        lambdaUpdate()
            .setSql("like_count = COALESCE(like_count,0) + 1")
            .eq(CommunityPost::getId, postId)
            .update();
    }

    @Override
    public void collectPost(Long userId, Long postId) {
        PostCollect existing = postCollectService.lambdaQuery()
            .eq(PostCollect::getUserId, userId)
            .eq(PostCollect::getTargetType, "post")
            .eq(PostCollect::getTargetId, postId)
            .one();
        if (existing != null) {
            throw new BusinessException("已收藏");
        }
        PostCollect collect = new PostCollect();
        collect.setUserId(userId);
        collect.setTargetType("post");
        collect.setTargetId(postId);
        collect.setCreateTime(LocalDateTime.now());
        postCollectService.save(collect);
        lambdaUpdate()
            .setSql("collect_count = COALESCE(collect_count,0) + 1")
            .eq(CommunityPost::getId, postId)
            .update();
    }

    @Override
    public void unlikePost(Long userId, Long postId) {
        PostLike existing = postLikeService.lambdaQuery()
            .eq(PostLike::getUserId, userId)
            .eq(PostLike::getTargetType, "post")
            .eq(PostLike::getTargetId, postId)
            .one();
        if (existing == null) {
            throw new BusinessException("未点赞");
        }
        postLikeService.removeById(existing.getId());
        lambdaUpdate()
            .setSql("like_count = GREATEST(COALESCE(like_count,0) - 1, 0)")
            .eq(CommunityPost::getId, postId)
            .update();
    }

    @Override
    public void uncollectPost(Long userId, Long postId) {
        PostCollect existing = postCollectService.lambdaQuery()
            .eq(PostCollect::getUserId, userId)
            .eq(PostCollect::getTargetType, "post")
            .eq(PostCollect::getTargetId, postId)
            .one();
        if (existing == null) {
            throw new BusinessException("未收藏");
        }
        postCollectService.removeById(existing.getId());
        lambdaUpdate()
            .setSql("collect_count = GREATEST(COALESCE(collect_count,0) - 1, 0)")
            .eq(CommunityPost::getId, postId)
            .update();
    }
}
