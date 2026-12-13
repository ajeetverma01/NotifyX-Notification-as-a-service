package notifyx_backend.controller;


import jakarta.validation.Valid;
import notifyx_backend.dto.ApiKeyRes;
import notifyx_backend.dto.CreateApiKeyReq;
import notifyx_backend.service.ApiKeyService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
}
