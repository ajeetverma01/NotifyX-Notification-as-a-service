package notifyx_backend.controller;


import jakarta.validation.Valid;
import notifyx_backend.dto.NotificationResponse;
import notifyx_backend.dto.SendNotificationRequest;
import notifyx_backend.entity.Notification;
import notifyx_backend.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse sendNotification(@Valid @RequestBody SendNotificationRequest req, Authentication auth){
        Long appId= Long.valueOf(auth.getName());
        return notificationService.sendNotification(appId, req);
    }
}
