package com.ecoloop.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminAccountInitializerTest {

    @Mock
    private UserProfileRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void createsConfiguredAdminWithHashedPassword() throws Exception {
        when(userRepository.findByEmailIgnoreCase("admin@example.test")).thenReturn(Optional.empty());

        AdminAccountInitializer initializer = initializer(
                "admin@example.test",
                "AdminSecure123!",
                "EcoLoop Admin"
        );
        initializer.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userRepository).saveAndFlush(captor.capture());
        UserProfile saved = captor.getValue();
        assertThat(saved.getUserRole()).isEqualTo("ADMIN");
        assertThat(saved.getEmail()).isEqualTo("admin@example.test");
        assertThat(saved.getPasswordHash()).isNotEqualTo("AdminSecure123!");
        assertThat(passwordEncoder.matches("AdminSecure123!", saved.getPasswordHash())).isTrue();
    }

    @Test
    void existingAdminIsNotResetOrOverwritten() throws Exception {
        UserProfile existingAdmin = new UserProfile();
        existingAdmin.setUserRole("ADMIN");
        when(userRepository.findByEmailIgnoreCase("admin@example.test"))
                .thenReturn(Optional.of(existingAdmin));

        initializer("admin@example.test", "AnotherSecure123!", "EcoLoop Admin")
                .run(new DefaultApplicationArguments(new String[0]));

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void refusesToPromoteAnExistingNonAdminAccount() {
        UserProfile existingCitizen = new UserProfile();
        existingCitizen.setUserRole("CITIZEN");
        when(userRepository.findByEmailIgnoreCase("admin@example.test"))
                .thenReturn(Optional.of(existingCitizen));

        assertThatThrownBy(() -> initializer(
                "admin@example.test",
                "AnotherSecure123!",
                "EcoLoop Admin"
        ).run(new DefaultApplicationArguments(new String[0])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-admin account");

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsMissingOrWeakBootstrapCredentials() {
        assertThatThrownBy(() -> initializer(
                "",
                "",
                "EcoLoop Admin"
        ).run(new DefaultApplicationArguments(new String[0])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_EMAIL and ADMIN_PASSWORD");

        assertThatThrownBy(() -> initializer(
                "admin@example.test",
                "weak",
                "EcoLoop Admin"
        ).run(new DefaultApplicationArguments(new String[0])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_PASSWORD");
    }

    private AdminAccountInitializer initializer(String email, String password, String fullName) {
        return new AdminAccountInitializer(
                userRepository,
                passwordEncoder,
                email,
                password,
                fullName
        );
    }
}
