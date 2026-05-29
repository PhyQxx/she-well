package com.shewell.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shewell.entity.Notification;

public interface NotificationService extends IService<Notification> {

    Page<Notification> getUserNotifications(Long userId, int page, int size);

    long getUnreadCount(Long userId);

    void markRead(Long id, Long userId);

    void markAllRead(Long userId);
}
