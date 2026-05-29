package com.shewell.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shewell.entity.KnowledgeArticle;

public interface KnowledgeArticleService extends IService<KnowledgeArticle> {

    Page<KnowledgeArticle> getArticles(Long categoryId, int page, int size);

    Page<KnowledgeArticle> searchArticles(String keyword, String tag, int page, int size);
}
