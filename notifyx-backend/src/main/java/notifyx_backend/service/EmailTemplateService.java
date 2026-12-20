package notifyx_backend.service;

import notifyx_backend.dto.CreateEmailTemplateRequest;
import notifyx_backend.dto.EmailTemplateResponse;
import notifyx_backend.dto.UpdateEmailTemplateRequest;
import notifyx_backend.entity.Application;
import notifyx_backend.entity.EmailTemplate;
import notifyx_backend.entity.User;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.EmailTemplateRepository;
import notifyx_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmailTemplateService {
    private final EmailTemplateRepository emailTemplateRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public EmailTemplateService(
            EmailTemplateRepository emailTemplateRepository,
            ApplicationRepository applicationRepository,
            UserRepository userRepository
    ) {
        this.emailTemplateRepository = emailTemplateRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    private Application getOwnedApps(Long appId, String userEmail){
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return applicationRepository.findByIdAndUserId(appId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found"));
    }

//    For creating template
    public EmailTemplateResponse createTemplate(Long appId, String userEmail, CreateEmailTemplateRequest req){
        Application app = getOwnedApps(appId,userEmail);
        if (emailTemplateRepository.existsByApplicationIdAndName(appId,app.getName())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Template name already exists");
        }
        EmailTemplate template = new EmailTemplate();
        template.setApplication(app);
        template.setBody(req.getBody());
        template.setName(req.getName());
        template.setSubject(req.getSubject());
        return mapToResponse(emailTemplateRepository.save(template));
    }
//    get all template
    public List<EmailTemplateResponse> getTemplates(Long appId, String userEmail){
        getOwnedApps(appId,userEmail);
        return emailTemplateRepository.findAllByApplicationId(appId)
                .stream().map(this::mapToResponse).toList();
    }

//    Get template By id
    public EmailTemplateResponse getTemplate(Long applicationId, Long templateId, String userEmail) {
        getOwnedApps(applicationId, userEmail);

        EmailTemplate template = emailTemplateRepository
                .findByIdAndApplicationId(templateId, applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Email template not found"));

        return mapToResponse(template);
    }

//Update templates
    public EmailTemplateResponse updateTemplate(Long appId, Long tempId, String userEmail, UpdateEmailTemplateRequest req){
        getOwnedApps(appId,userEmail);
        EmailTemplate template = emailTemplateRepository
                .findByIdAndApplicationId(tempId, appId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Email template not found"));

        if (!template.getName().equals(req.getName()) && emailTemplateRepository.existsByApplicationIdAndName(appId,
                req.getName())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Template name already exists");
        }
        template.setName(req.getName());
        template.setSubject(req.getSubject());
        template.setBody(req.getBody());

        return mapToResponse(emailTemplateRepository.save(template));
    }

//    Delete template
public void deleteTemplate(Long appId, Long tempId, String userEmail) {
    getOwnedApps(appId, userEmail);

    EmailTemplate template = emailTemplateRepository
            .findByIdAndApplicationId(tempId, appId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Email template not found"));

    emailTemplateRepository.delete(template);
}


//    For mapping
private EmailTemplateResponse mapToResponse(EmailTemplate template) {

    EmailTemplateResponse response = new EmailTemplateResponse();

    response.setId(template.getId());
    response.setName(template.getName());
    response.setSubject(template.getSubject());
    response.setBody(template.getBody());
    response.setCreatedAt(template.getCreatedAt());
    response.setUpdatedAt(template.getUpdatedAt());

    return response;
}
}
