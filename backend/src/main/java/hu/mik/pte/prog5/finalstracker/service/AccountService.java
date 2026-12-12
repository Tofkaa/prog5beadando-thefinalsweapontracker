package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.model.Account;
import hu.mik.pte.prog5.finalstracker.model.AccountRole;
import hu.mik.pte.prog5.finalstracker.repository.AccountRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AccountService implements UserDetailsService {
    private static final Pattern USERNAME = Pattern.compile("[a-zA-Z0-9_]{3,32}");

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String password) {
        String normalized = validateCredentials(username, password);
        Account account = new Account(normalized, passwordEncoder.encode(password));
        try {
            accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException exception) {
            if (accountRepository.existsByUsername(normalized)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already taken.");
            }
            throw exception;
        }
    }

    public void initializeAdmin(String username, String password) {
        String normalized = validateCredentials(username, password);
        Account existing = accountRepository.findByUsername(normalized).orElse(null);
        if (existing == null) {
            accountRepository.save(Account.admin(normalized, passwordEncoder.encode(password)));
        } else if (existing.getRole() != AccountRole.ADMIN) {
            throw new IllegalStateException("The configured admin username already belongs to a user account.");
        }
    }

    private String validateCredentials(String username, String password) {
        String enteredUsername = username == null ? "" : username.strip();
        if (!USERNAME.matcher(enteredUsername).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use 3–32 letters, digits or underscores for the username.");
        }
        if (password == null || password.isBlank() || password.length() < 8
                || password.length() > 72 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Use a password of at least 8 characters and at most 72 UTF-8 bytes.");
        }

        return normalize(enteredUsername);
    }

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) {
        Account account = accountRepository.findByUsername(normalize(username))
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .build();
    }

    private String normalize(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }
}
