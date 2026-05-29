package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.KnowledgeArticle;
import com.shewell.mapper.KnowledgeArticleMapper;
import com.shewell.service.KnowledgeArticleService;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeArticleServiceImpl extends ServiceImpl<KnowledgeArticleMapper, KnowledgeArticle> implements KnowledgeArticleService {

    @Override
    public Page<KnowledgeArticle> getArticles(Long categoryId, int page, int size) {
        return page(new Page<>(page, size), lambdaQuery()
            .eq(categoryId != null, KnowledgeArticle::getCategoryId, categoryId)
            .eq(KnowledgeArticle::getStatus, 1)
            .orderByDesc(KnowledgeArticle::getPublishTime));
    }

    @Override
    public Page<KnowledgeArticle> searchArticles(String keyword, String tag, int page, int size) {
        var query = lambdaQuery().eq(KnowledgeArticle::getStatus, 1);
        if (keyword != null && !keyword.isBlank()) {
            query.and(q -> q.like(KnowledgeArticle::getTitle, keyword)
                .or().like(KnowledgeArticle::getSummary, keyword));
        }
        if (tag != null && !tag.isBlank()) {
            query.like(KnowledgeArticle::getTags, tag);
        }
        query.orderByDesc(KnowledgeArticle::getPublishTime);
        return page(new Page<>(page, size), query);
    }
}
