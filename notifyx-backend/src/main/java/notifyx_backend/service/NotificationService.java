package notifyx_backend.service;

import notifyx_backend.dto.NotificationResponse;
import notifyx_backend.dto.SendNotificationRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.entity.EmailTemplate;
import notifyx_backend.entity.Notification;
import notifyx_backend.entity.User;
import notifyx_backend.enums.NotificationStatus;
import notifyx_backend.exception.ApplicationNotFoundException;
import notifyx_backend.exception.UserNotFoundException;
import notifyx_backend.kafka.NotificationProducer;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.EmailTemplateRepository;
import notifyx_backend.repository.NotificationRepository;
import notifyx_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepo;
    private final ApplicationRepository appRepo;
    private final UserRepository userRepo;
    private final EmailTemplateRepository emailTemplateRepository;
    private final EmailService emailService;
    private final NotificationProducer notificationProducer;
    public NotificationService(NotificationRepository repo, ApplicationRepository appRepo, UserRepository userRepo, EmailTemplateRepository emailTemplateRepository, EmailService emailService, NotificationProducer notificationProducer) {
        this.notificationRepo = repo;
        this.appRepo = appRepo;
        this.userRepo = userRepo;
        this.emailTemplateRepository = emailTemplateRepository;
        this.emailService = emailService;
        this.notificationProducer = notificationProducer;
    }

    public NotificationResponse sendNotification(Long appId, SendNotificationRequest request) {

            String subject;
            String body;

            if (request.getTemplateId() != null) {

                EmailTemplate template = emailTemplateRepository
                        .findByIdAndApplicationId(
                                request.getTemplateId(),
                                appId
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Email template not found"
                                )
                        );

                subject = processTemplate(template.getSubject(), request.getData());
                body = processTemplate(template.getBody(), request.getData());

            } else {
                subject = request.getSubject();
                body = request.getBody();
            }

            Notification notification = new Notification();

            notification.setApplication(
                    appRepo.findById(appId)
                            .orElseThrow(() ->
                                    new ApplicationNotFoundException("Application not found")
                            )
            );

            notification.setRecipient(request.getRecipient());
            notification.setSubject(subject);
            notification.setBody(body);

            // Save notification as PENDING
            Notification savedNotification = notificationRepo.save(notification);

        notificationProducer.sendNotificationEvent(
                savedNotification.getId()
        );
            // Save updated status
//            savedNotification = notificationRepo.save(savedNotification);

            NotificationResponse response = new NotificationResponse();

            response.setId(savedNotification.getId());
            response.setRecipient(savedNotification.getRecipient());
            response.setSubject(savedNotification.getSubject());
            response.setStatus(savedNotification.getStatus());
            response.setCreatedAt(savedNotification.getCreatedAt());

            return response;

    }
    private String processTemplate(String content, Map<String, String> data) {

        for (Map.Entry<String, String> entry : data.entrySet()) {

            String placeholder = "{{" + entry.getKey() + "}}";

            content = content.replace(placeholder, entry.getValue());
        }

        return content;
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


    public NotificationResponse getNotificationById(
            Long appId,
            Long notificationId,
            String userEmail) {

        User user = userRepo.findByEmail(userEmail).orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Application app = appRepo.findByIdAndUserId(appId, user.getId()).orElseThrow(() ->
                        new ApplicationNotFoundException("Application not found"));

        Notification notification = notificationRepo
                .findByIdAndApplicationId(notificationId, app.getId()).orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));

        NotificationResponse response = new NotificationResponse();

        response.setId(notification.getId());
        response.setRecipient(notification.getRecipient());
        response.setSubject(notification.getSubject());
        response.setStatus(notification.getStatus());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }

}
