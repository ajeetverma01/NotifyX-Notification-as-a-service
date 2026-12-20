package notifyx_backend.controller;

import jakarta.validation.Valid;
import notifyx_backend.dto.CreateEmailTemplateRequest;
import notifyx_backend.dto.UpdateEmailTemplateRequest;
import notifyx_backend.dto.EmailTemplateResponse;
import notifyx_backend.service.EmailTemplateService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationId}/templates")
public class EmailTemplateController {

    private final EmailTemplateService emailTemplateService;

    public EmailTemplateController(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmailTemplateResponse createTemplate(
            @PathVariable Long applicationId,
            @Valid @RequestBody CreateEmailTemplateRequest request,
            Authentication authentication
    ) {
        return emailTemplateService.createTemplate(
                applicationId, authentication.getName(), request);
    }

    @GetMapping
    public List<EmailTemplateResponse> getTemplates(
            @PathVariable Long applicationId,
            Authentication authentication
    ) {
        return emailTemplateService.getTemplates(
                applicationId, authentication.getName());
    }

    @GetMapping("/{templateId}")
    public EmailTemplateResponse getTemplate(
            @PathVariable Long applicationId,
            @PathVariable Long templateId,
            Authentication authentication
    ) {
        return emailTemplateService.getTemplate(
                applicationId, templateId, authentication.getName());
    }

    @PutMapping("/{templateId}")
    public EmailTemplateResponse updateTemplate(
            @PathVariable Long applicationId,
            @PathVariable Long templateId,
            @Valid @RequestBody UpdateEmailTemplateRequest request,
            Authentication authentication
    ) {
        return emailTemplateService.updateTemplate(
                applicationId, templateId, authentication.getName(), request);
    }

    @DeleteMapping("/{templateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTemplate(
            @PathVariable Long applicationId,
            @PathVariable Long templateId,
            Authentication authentication
    ) {
        emailTemplateService.deleteTemplate(
                applicationId, templateId, authentication.getName());
    }
}