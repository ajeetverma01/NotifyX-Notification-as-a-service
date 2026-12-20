package notifyx_backend.repository;

import notifyx_backend.entity.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    List<EmailTemplate> findAllByApplicationId(Long applicationId);

    Optional<EmailTemplate> findByIdAndApplicationId(Long id, Long applicationId);

    boolean existsByApplicationIdAndName(Long applicationId, String name);
}