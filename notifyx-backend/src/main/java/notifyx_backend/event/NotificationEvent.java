package notifyx_backend.event;

public class NotificationEvent {

    private Long notificationId;

    public NotificationEvent() {
    }

    public NotificationEvent(Long notificationId) {
        this.notificationId = notificationId;
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
}