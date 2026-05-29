package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.AiChatHistory;
import com.shewell.mapper.AiChatHistoryMapper;
import com.shewell.service.AiChatHistoryService;
import org.springframework.stereotype.Service;

@Service
public class AiChatHistoryServiceImpl extends ServiceImpl<AiChatHistoryMapper, AiChatHistory> implements AiChatHistoryService {
}
