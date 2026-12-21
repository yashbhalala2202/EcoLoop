package com.ecoloop.backend.repository;

import java.util.Optional;

import com.ecoloop.backend.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByEmailIgnoreCase(String email);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
