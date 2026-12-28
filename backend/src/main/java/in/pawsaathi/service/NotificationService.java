package in.pawsaathi.service;

import in.pawsaathi.model.NotificationResponse;

import java.util.List;

public interface NotificationService {
    List<NotificationResponse> list(long userId);

    void markRead(long userId, long notificationId);
}
