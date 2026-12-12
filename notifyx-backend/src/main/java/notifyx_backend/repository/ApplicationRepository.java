
package notifyx_backend.repository;

import notifyx_backend.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findAllByUserId(Long userId);

    boolean existsByUserIdAndName(Long userId, String name);
}
