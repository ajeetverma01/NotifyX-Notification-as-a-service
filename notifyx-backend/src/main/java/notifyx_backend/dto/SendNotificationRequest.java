package notifyx_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.AssertTrue;

import java.util.Map;

public class SendNotificationRequest {

    @NotBlank
    @Email
    private String recipient;

    private String subject;

    private String body;

    private Long templateId;

    private Map<String, String> data;

    @AssertTrue(message = "Provide either subject and body OR templateId and data")
    public boolean isValidNotificationRequest() {

        boolean directMode =
                subject != null && !subject.isBlank()
                        && body != null && !body.isBlank()
                        && templateId == null && data == null;

        boolean templateMode =
                templateId != null && templateId > 0
                        && data != null
                        && subject == null && body == null;

        return directMode || templateMode;
    }

    // Getters and setters

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }
}