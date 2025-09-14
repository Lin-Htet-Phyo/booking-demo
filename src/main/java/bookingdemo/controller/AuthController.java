package bookingdemo.controller;

import bookingdemo.dto.UserDto;
import bookingdemo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/auth")
@Tag(name = "Authentication", description = "APIs for user registration and login")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Operation(summary = "Register a new user")
    @PostMapping(path = "/register")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@Valid @RequestBody UserDto registerRequest) throws Exception {
        authService.register(registerRequest);
    }

    @Operation(summary = "Login user and return JWT token")
    @PostMapping(path = "/login")
    public ResponseEntity<String> login(@Valid @RequestBody UserDto loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }
}
