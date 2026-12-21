package com.ecoloop.backend.service;

import com.ecoloop.backend.dto.UpdateUserProfileRequest;
import com.ecoloop.backend.dto.UserProfileResponse;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.exception.ProfilePhoneAlreadyInUseException;
import com.ecoloop.backend.exception.UserProfileNotFoundException;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(String authenticatedEmail) {
        return toResponse(findByEmail(authenticatedEmail));
    }

    @Transactional
    public UserProfileResponse updateMyProfile(
            String authenticatedEmail,
            UpdateUserProfileRequest request
    ) {
        UserProfile profile = findByEmail(authenticatedEmail);
        String phone = normalizeOptional(request.phone());
        if (phone != null && userProfileRepository.existsByPhoneAndIdNot(phone, profile.getId())) {
            throw new ProfilePhoneAlreadyInUseException();
        }

        profile.setFullName(request.fullName().trim());
        profile.setPhone(phone);
        profile.setAddress(normalizeOptional(request.address()));
        profile.setCity(normalizeOptional(request.city()));
        profile.setAvatarUrl(normalizeOptional(request.avatarUrl()));

        try {
            return toResponse(userProfileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new ProfilePhoneAlreadyInUseException();
        }
    }

    private UserProfile findByEmail(String authenticatedEmail) {
        return userProfileRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(UserProfileNotFoundException::new);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getCity(),
                profile.getAvatarUrl()
        );
    }
}
