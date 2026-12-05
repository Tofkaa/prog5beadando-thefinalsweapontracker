package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.service.AccountService;
import hu.mik.pte.prog5.finalstracker.model.AccountRole;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/session")
    public ResponseEntity<SessionDto> session(Authentication authentication, CsrfToken token) {
        token.getToken();
        if (authentication == null) {
            return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
        }
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new SessionDto(authentication.getName(), admin ? AccountRole.ADMIN : AccountRole.USER));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegistrationRequest request) {
        accountService.register(request.username(), request.password());
    }

    public record SessionDto(String username, AccountRole role) {}
    public record RegistrationRequest(String username, String password) {}
}
