package notifyx_backend.repository;

import notifyx_backend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findAllByApplicationId(Long applicationId);

    Optional<Notification> findByIdAndApplicationId(Long id, Long applicationId);
}