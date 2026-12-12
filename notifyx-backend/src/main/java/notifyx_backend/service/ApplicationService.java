package notifyx_backend.service;

import notifyx_backend.entity.Application;
import notifyx_backend.entity.User;
import notifyx_backend.exception.ApplicationAlreadyExistsException;
import notifyx_backend.exception.UserNotFoundException;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public ApplicationService(ApplicationRepository applicationRepository, UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }
    public Application createApplication(String email, String name, String description){
        User user = userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException("User not found"));
        if(applicationRepository.existsByUserIdAndName(user.getId(), name)){
            throw new ApplicationAlreadyExistsException("Application name already exists.");
        }
        Application application = new Application();
        application.setName(name);
        application.setUser(user);
        application.setDescription(description);
        return applicationRepository.save(application);
    }


    public List<Application> getUserApplications(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new UserNotFoundException("User not found"));
        return applicationRepository.findAllByUserId(user.getId());
    }
}
