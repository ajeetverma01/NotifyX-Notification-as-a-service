package notifyx_backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiKeyTestController {

    @GetMapping("/api/test-api-key")
    public String testApiKey(Authentication authentication) {

        return "Authenticated Application ID: "
                + authentication.getName();
    }
}