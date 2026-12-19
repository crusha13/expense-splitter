package com.crusha13.splitapp.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
public class UserRepositoryTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:19-alpine3.25");

    @Autowired
    private UserRepository userRepo;

    @Test
    void findByEmail_findsUser() {
        User saved = userRepo.saveAndFlush(
                new User("example@example.com", "asdfsdf", "dentist"));

        Optional<User> found = userRepo.findByEmail("example@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getUserId()).isEqualTo(saved.getUserId());
        assertThat(found.get().getDisplayName()).isEqualTo("dentist");
    }

    @Test
    void findByEmail_emailDoesNotExistReturnEmpty() {
        userRepo.saveAndFlush(
                new User("example@example.com", "asdfsdf", "dentist"));

        Optional<User> found = userRepo.findByEmail("wrongemail@example.com");

        assertThat(found).isEmpty();
    }

    @Test
    void saveDuplicateEmail_rejectValue() {
        userRepo.saveAndFlush(
                new User("example@example.com", "afasf", "dentist")
        );

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepo.saveAndFlush(
                        new User("example@example.com", "hash", "crusha13")));
    }

    @Test
    void saveEmailMixedCase_storedAsLower() {
        String lower_email = "example@example.com";
        userRepo.saveAndFlush(
                new User("eXAMPLE@exAMple.com", "hash", "dentist")
        );

        Optional<User> found = userRepo.findByEmail(lower_email);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo(lower_email);
    }
}
