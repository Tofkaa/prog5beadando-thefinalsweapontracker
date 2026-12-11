package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.model.Account;
import hu.mik.pte.prog5.finalstracker.model.AccountRole;
import hu.mik.pte.prog5.finalstracker.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock
    private AccountRepository repository;
    @Mock
    private PasswordEncoder encoder;

    private AccountService service;

    @BeforeEach
    void setUp() {
        service = new AccountService(repository, encoder);
    }

    @Test
    void usesNormalizedUsernameAndEncodedPasswordForRegularRegistration() {
        when(encoder.encode("sample-password")).thenReturn("encoded-password");

        service.register("  Demo_User  ", "sample-password");

        var saved = ArgumentCaptor.forClass(Account.class);
        verify(repository).saveAndFlush(saved.capture());
        assertEquals("demo_user", saved.getValue().getUsername());
        assertEquals("encoded-password", saved.getValue().getPasswordHash());
        assertEquals(AccountRole.USER, saved.getValue().getRole());
    }

    @Test
    void rejectsPasswordsExceedingBcryptUtf8Limit() {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.register("demo_user", "é".repeat(37)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository, encoder);
    }

    @Test
    void reportsDuplicateUsernamesAsConflicts() {
        when(encoder.encode("sample-password")).thenReturn("encoded-password");
        when(repository.saveAndFlush(any(Account.class))).thenThrow(new DataIntegrityViolationException("duplicate"));
        when(repository.existsByUsername("demo_user")).thenReturn(true);

        var error = assertThrows(ResponseStatusException.class,
                () -> service.register("Demo_User", "sample-password"));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void adminInitializationRefusesToPromoteAnExistingRegularAccount() {
        when(repository.findByUsername("demo_user")).thenReturn(Optional.of(new Account("demo_user", "hash")));

        assertThrows(IllegalStateException.class, () -> service.initializeAdmin("Demo_User", "sample-password"));

        verify(repository).findByUsername("demo_user");
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(encoder);
    }
}
