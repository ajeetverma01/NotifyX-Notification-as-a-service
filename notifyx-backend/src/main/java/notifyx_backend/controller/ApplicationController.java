package notifyx_backend.controller;


import jakarta.validation.Valid;
import notifyx_backend.dto.ApplicationResponse;
import notifyx_backend.dto.CreateApplicationRequest;
import notifyx_backend.dto.UpdateApplicationRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse createApplication(@Valid @RequestBody CreateApplicationRequest applicationRequest,
                                                 Authentication authentication){
        Application application = applicationService.createApplication(authentication.getName(),
                applicationRequest.getName(), applicationRequest.getDescription());
        return new ApplicationResponse(application.getId(),application.getName(),application.getDescription(),
                application.getCreatedAt());
    }


    @GetMapping
    public List<ApplicationResponse> getUserApps(Authentication auth){
        List<Application> apps = applicationService.getUserApplications(auth.getName());

        return apps.stream()
                .map(application -> new ApplicationResponse(
                        application.getId(),
                        application.getName(),
                        application.getDescription(),
                        application.getCreatedAt()
                ))
                .toList();
    }

    @GetMapping("/{id}")
    public ApplicationResponse getAppsById(Authentication auth, @PathVariable Long id){
        Application application = applicationService.getApplicationById(id,auth.getName());
        return new ApplicationResponse(
                application.getId(),
                application.getName(),
                application.getDescription(),
                application.getCreatedAt()
        );
    }

    @PutMapping("/{id}")
    public ApplicationResponse updateApp(@PathVariable Long id, @Valid @RequestBody UpdateApplicationRequest req,
                                         Authentication auth){
        Application app = applicationService.updateApp(id,auth.getName(),req.getName(),req.getDescription());
        return new ApplicationResponse(
                app.getId(),
                app.getName(),
                app.getDescription(),
                app.getCreatedAt()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteApp(@PathVariable Long id, Authentication auth){
        applicationService.deleteApp(id,auth.getName());
    }
}
