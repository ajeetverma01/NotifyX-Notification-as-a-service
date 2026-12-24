package notifyx_backend.kafka;

import notifyx_backend.entity.Notification;
import notifyx_backend.enums.NotificationStatus;
import notifyx_backend.repository.NotificationRepository;
import notifyx_backend.service.EmailService;
import notifyx_backend.event.NotificationEvent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.annotation.DltHandler;

@Service
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationConsumer(
            NotificationRepository notificationRepository,
            EmailService emailService
    ) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    @RetryableTopic(attempts = "4")
    @KafkaListener(topics = "notification-events", groupId = "notifyx-group")
    public void consume(NotificationEvent event) {

        Notification notification = notificationRepository
                .findById(event.getNotificationId())
                .orElseThrow(() ->
                        new RuntimeException("Notification not found")
                );

        notification.setStatus(NotificationStatus.PROCESSING);
        notificationRepository.save(notification);

        try {
            emailService.sendEmail(
                    notification.getRecipient(),
                    notification.getSubject(),
                    notification.getBody()
            );

            notification.setStatus(NotificationStatus.SENT);
            notificationRepository.save(notification);

        } catch (Exception e) {

            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);

            throw new RuntimeException(
                    "Email delivery failed for notification ID: "
                            + notification.getId(),
                    e
            );
        }
    }

    @DltHandler
    public void handleDlt(NotificationEvent event) {

        Notification notification = notificationRepository
                .findById(event.getNotificationId())
                .orElseThrow(() ->
                        new RuntimeException("Notification not found")
                );

        notification.setStatus(NotificationStatus.FAILED);
        notificationRepository.save(notification);

        System.err.println(
                "Notification permanently failed: "
                        + notification.getId()
        );
    }
}