package com.ecoloop.backend.repository;

import java.util.Optional;

import com.ecoloop.backend.entity.UserProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from UserProfile user where lower(user.email) = lower(:email)")
    Optional<UserProfile> findByEmailIgnoreCaseForUpdate(@Param("email") String email);
}
