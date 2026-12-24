package notifyx_backend.controller;

import notifyx_backend.dto.NotificationResponse;
import notifyx_backend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationId}/notifications")
public class NotificationHistoryController {
    private final NotificationService service;

    public NotificationHistoryController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications(@PathVariable Long applicationId, Authentication auth){
        return service.getNotifications(applicationId, auth.getName());

    }


    @GetMapping("/{notificationId}")
    public NotificationResponse getNotification(
            @PathVariable Long applicationId,
            @PathVariable Long notificationId,
            Authentication auth) {

        return service.getNotificationById(
                applicationId,
                notificationId,
                auth.getName()
        );
    }

}
