
package notifyx_backend.controller;

import jakarta.validation.Valid;
import notifyx_backend.dto.RegisterRequest;
import notifyx_backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@Valid @RequestBody RegisterRequest request) {

        userService.register(request);

        return "User registered successfully";
    }
}
