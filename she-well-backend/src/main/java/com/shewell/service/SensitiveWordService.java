package com.shewell.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shewell.entity.SensitiveWord;

import java.util.List;

public interface SensitiveWordService extends IService<SensitiveWord> {

    boolean containsSensitiveWord(String text);

    List<String> findSensitiveWords(String text);
}
