package notifyx_backend.service;

import notifyx_backend.dto.NotificationResponse;
import notifyx_backend.dto.SendNotificationRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.entity.Notification;
import notifyx_backend.entity.User;
import notifyx_backend.exception.ApplicationNotFoundException;
import notifyx_backend.exception.UserNotFoundException;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.NotificationRepository;
import notifyx_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepo;
    private final ApplicationRepository appRepo;
    private final UserRepository userRepo;
    public NotificationService(NotificationRepository repo, ApplicationRepository appRepo, UserRepository userRepo) {
        this.notificationRepo = repo;
        this.appRepo = appRepo;
        this.userRepo = userRepo;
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

    public List<NotificationResponse> getNotifications(Long appId, String userEmail){
        User user = userRepo.findByEmail(userEmail).orElseThrow(()-> new UserNotFoundException("User not found."));
        Application app=
                appRepo.findByIdAndUserId(appId, user.getId()).orElseThrow(()->new ApplicationNotFoundException("App " +
                        "not found"));

        return notificationRepo.findAllByApplicationId(app.getId())
                .stream()
                .map(notification -> {
                    NotificationResponse response = new NotificationResponse();
                    response.setId(notification.getId());
                    response.setRecipient(notification.getRecipient());
                    response.setSubject(notification.getSubject());
                    response.setStatus(notification.getStatus());
                    response.setCreatedAt(notification.getCreatedAt());
                    return response;
                })
                .toList();

    }
}
