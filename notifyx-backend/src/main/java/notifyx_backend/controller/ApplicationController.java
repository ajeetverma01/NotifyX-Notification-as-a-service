package notifyx_backend.controller;


import jakarta.validation.Valid;
import notifyx_backend.dto.ApplicationResponse;
import notifyx_backend.dto.CreateApplicationRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
}
