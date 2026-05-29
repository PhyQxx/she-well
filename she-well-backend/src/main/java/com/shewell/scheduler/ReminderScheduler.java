package com.shewell.scheduler;

import com.shewell.entity.Notification;
import com.shewell.entity.Reminder;
import com.shewell.service.NotificationService;
import com.shewell.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderService reminderService;
    private final NotificationService notificationService;
    private final StringRedisTemplate redisTemplate;

    private static final String REMINDER_LOCK_PREFIX = "reminder:lock:";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @Scheduled(cron = "0 * * * * *")
    public void checkReminders() {
        String nowTime = LocalTime.now().format(TIME_FMT);
        LocalDate today = LocalDate.now();

        List<Reminder> reminders = reminderService.lambdaQuery()
            .eq(Reminder::getEnabled, true)
            .list();

        for (Reminder r : reminders) {
            if (!shouldTrigger(r, nowTime)) continue;

            String lockKey = REMINDER_LOCK_PREFIX + r.getId() + ":" + today;
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", Duration.ofHours(23));
            if (Boolean.FALSE.equals(acquired)) continue;

            createNotification(r);
        }
    }

    private boolean shouldTrigger(Reminder r, String nowTime) {
        if (r.getRemindTime() == null) return false;
        return r.getRemindTime().equals(nowTime);
    }

    private void createNotification(Reminder r) {
        Notification n = new Notification();
        n.setUserId(r.getUserId());
        n.setType("reminder");
        n.setTitle(r.getTitle() != null ? r.getTitle() : "健康提醒");
        n.setContent(r.getContent() != null ? r.getContent() : "您有一个健康提醒");
        n.setIsRead(0);
        n.setCreateTime(LocalDateTime.now());
        notificationService.save(n);
        log.info("Created notification for user {} from reminder {}", r.getUserId(), r.getId());
    }
}
