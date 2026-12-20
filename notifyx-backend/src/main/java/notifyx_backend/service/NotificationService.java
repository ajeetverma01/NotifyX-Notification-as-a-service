package notifyx_backend.service;

import notifyx_backend.dto.NotificationResponse;
import notifyx_backend.dto.SendNotificationRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.entity.Notification;
import notifyx_backend.exception.ApplicationNotFoundException;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepo;
    private final ApplicationRepository appRepo;

    public NotificationService(NotificationRepository repo, ApplicationRepository appRepo) {
        this.notificationRepo = repo;
        this.appRepo = appRepo;
    }

    public NotificationResponse sendNotification(Long appId, SendNotificationRequest req){
        Application app = appRepo.findById(appId).orElseThrow(()-> new ApplicationNotFoundException("Application not " +
                "found"));

        Notification notification = new Notification();
        notification.setApplication(app);
        notification.setRecipient(req.getRecipient());
        notification.setBody(req.getBody());
        notification.setSubject(req.getSubject());

        Notification savedNot = notificationRepo.save(notification);

        NotificationResponse response = new NotificationResponse();

        response.setId(savedNot.getId());
        response.setRecipient(savedNot.getRecipient());
        response.setSubject(savedNot.getSubject());
        response.setStatus(savedNot.getStatus());
        response.setCreatedAt(savedNot.getCreatedAt());

        return response;

    }
}
