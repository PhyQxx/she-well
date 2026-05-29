package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.SensitiveWord;
import com.shewell.mapper.SensitiveWordMapper;
import com.shewell.service.SensitiveWordService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {

    @Override
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) return false;
        List<SensitiveWord> words = lambdaQuery().eq(SensitiveWord::getStatus, 1).list();
        String lower = text.toLowerCase();
        return words.stream().anyMatch(w -> lower.contains(w.getWord().toLowerCase()));
    }

    @Override
    public List<String> findSensitiveWords(String text) {
        if (text == null || text.isEmpty()) return List.of();
        List<SensitiveWord> words = lambdaQuery().eq(SensitiveWord::getStatus, 1).list();
        String lower = text.toLowerCase();
        return words.stream()
            .filter(w -> lower.contains(w.getWord().toLowerCase()))
            .map(SensitiveWord::getWord)
            .collect(Collectors.toList());
    }
}
