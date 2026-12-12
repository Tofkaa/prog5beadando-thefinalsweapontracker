package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.service.AccountService;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminSeed implements ApplicationRunner {
    private final AccountService accounts;
    private final String username;
    private final String password;

    public AdminSeed(AccountService accounts, @Value("${FINALS_ADMIN_USERNAME:}") String username,
                     @Value("${FINALS_ADMIN_PASSWORD:}") String password) {
        this.accounts = accounts;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        if (username.isEmpty() && password.isEmpty()) {
            return;
        }
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Set both FINALS_ADMIN_USERNAME and FINALS_ADMIN_PASSWORD.");
        }
        accounts.initializeAdmin(username, password);
    }
}
