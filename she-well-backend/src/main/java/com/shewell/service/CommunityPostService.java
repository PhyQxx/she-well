package com.shewell.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shewell.entity.CommunityPost;

public interface CommunityPostService extends IService<CommunityPost> {

    CommunityPost createPost(Long userId, CommunityPost post);

    void likePost(Long userId, Long postId);

    void unlikePost(Long userId, Long postId);

    void collectPost(Long userId, Long postId);

    void uncollectPost(Long userId, Long postId);
}
