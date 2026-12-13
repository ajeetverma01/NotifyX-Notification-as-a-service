package notifyx_backend.controller;


import jakarta.validation.Valid;
import notifyx_backend.dto.ApiKeyRes;
import notifyx_backend.dto.CreateApiKeyReq;
import notifyx_backend.service.ApiKeyService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationID}/api-keys")
public class ApiKeyController {

    private final ApiKeyService service;

    public ApiKeyController(ApiKeyService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiKeyRes createApiKey(@PathVariable Long applicationID, @Valid @RequestBody CreateApiKeyReq req,
                                  Authentication auth){
        return service.createApiKey(applicationID, auth.getName(), req.getName());

    }

    @GetMapping
    public List<ApiKeyRes> getApiKeys(
            @PathVariable Long applicationID,
            Authentication authentication) {

        return service.getApiKeys(
                applicationID,
                authentication.getName()
        );
    }

    @DeleteMapping("/{apiKeyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeApiKey(@PathVariable Long applicationID, @PathVariable Long apiKeyId, Authentication auth){
        service.revokeApiKey(applicationID, apiKeyId, auth.getName());
    }
}
