package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import com.ecoloop.backend.dto.UpdateUserProfileRequest;
import com.ecoloop.backend.dto.UserProfileResponse;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.ProfilePhoneAlreadyInUseException;
import com.ecoloop.backend.exception.UserProfileNotFoundException;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileService userProfileService;

    private UserProfile profile;

    @BeforeEach
    void setUp() {
        profile = new UserProfile();
        profile.setId(7L);
        profile.setFullName("Asha Patel");
        profile.setEmail("asha@example.com");
        profile.setPhone("+919876543210");
        profile.setPasswordHash("never-return-this");
        profile.setUserRole("CITIZEN");
        profile.setAccountStatus("ACTIVE");
        profile.setCreatedAt(Instant.now());
        profile.setUpdatedAt(Instant.now());
    }

    @Test
    void getMyProfileReturnsOnlyPublicProfileFields() {
        when(userProfileRepository.findByEmailIgnoreCase("asha@example.com"))
                .thenReturn(Optional.of(profile));

        UserProfileResponse response = userProfileService.getMyProfile("asha@example.com");

        assertThat(response.email()).isEqualTo("asha@example.com");
        assertThat(response.fullName()).isEqualTo("Asha Patel");
    }

    @Test
    void updateMyProfilePersistsTrimmedValuesAndKeepsEmailImmutable() {
        UpdateUserProfileRequest request = new UpdateUserProfileRequest(
                "  Asha P.  ",
                "+919876543210",
                "  10 Green Street  ",
                "  Ahmedabad  ",
                "https://images.example.com/asha.png"
        );
        when(userProfileRepository.findByEmailIgnoreCase("asha@example.com"))
                .thenReturn(Optional.of(profile));
        when(userProfileRepository.existsByPhoneAndIdNot("+919876543210", 7L))
                .thenReturn(false);
        when(userProfileRepository.saveAndFlush(any(UserProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response =
                userProfileService.updateMyProfile("asha@example.com", request);

        assertThat(response.fullName()).isEqualTo("Asha P.");
        assertThat(response.email()).isEqualTo("asha@example.com");
        assertThat(response.address()).isEqualTo("10 Green Street");
        assertThat(response.city()).isEqualTo("Ahmedabad");
        assertThat(response.avatarUrl()).isEqualTo("https://images.example.com/asha.png");
        verify(userProfileRepository).saveAndFlush(profile);
    }

    @Test
    void updateMyProfileRejectsPhoneAlreadyOwnedByAnotherUser() {
        when(userProfileRepository.findByEmailIgnoreCase("asha@example.com"))
                .thenReturn(Optional.of(profile));
        when(userProfileRepository.existsByPhoneAndIdNot("+919999999999", 7L))
                .thenReturn(true);

        assertThatThrownBy(() -> userProfileService.updateMyProfile(
                "asha@example.com",
                new UpdateUserProfileRequest("Asha", "+919999999999", null, null, null)
        )).isInstanceOf(ProfilePhoneAlreadyInUseException.class);
    }

    @Test
    void profileLookupRequiresAnExistingAuthenticatedEmail() {
        when(userProfileRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userProfileService.getMyProfile("unknown@example.com"))
                .isInstanceOf(UserProfileNotFoundException.class);
    }
}
