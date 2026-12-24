package notifyx_backend.kafka;

import notifyx_backend.event.NotificationEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationProducer {

    private static final String TOPIC = "notification-events";

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    public NotificationProducer(
            KafkaTemplate<String, NotificationEvent> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendNotificationEvent(Long notificationId) {

        NotificationEvent event = new NotificationEvent(notificationId);

        kafkaTemplate.send(TOPIC, notificationId.toString(), event);
    }
}