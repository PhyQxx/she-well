package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.Notification;
import com.shewell.exception.BusinessException;
import com.shewell.mapper.NotificationMapper;
import com.shewell.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public Page<Notification> getUserNotifications(Long userId, int page, int size) {
        return page(new Page<>(page, size), lambdaQuery()
            .eq(Notification::getUserId, userId)
            .orderByDesc(Notification::getCreateTime));
    }

    @Override
    public long getUnreadCount(Long userId) {
        return lambdaQuery()
            .eq(Notification::getUserId, userId)
            .eq(Notification::getIsRead, 0)
            .count();
    }

    @Override
    public void markRead(Long id, Long userId) {
        Notification n = getById(id);
        if (n == null) throw new BusinessException("通知不存在");
        if (!n.getUserId().equals(userId)) throw new BusinessException("无权操作");
        n.setIsRead(1);
        n.setReadTime(LocalDateTime.now());
        updateById(n);
    }

    @Override
    public void markAllRead(Long userId) {
        lambdaUpdate()
            .eq(Notification::getUserId, userId)
            .eq(Notification::getIsRead, 0)
            .set(Notification::getIsRead, 1)
            .set(Notification::getReadTime, LocalDateTime.now())
            .update();
    }
}
