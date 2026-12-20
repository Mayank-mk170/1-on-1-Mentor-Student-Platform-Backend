
package com.mentorplatform.repository;

import com.mentorplatform.entity.StudentProfile;
import com.mentorplatform.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, UUID> {

    Optional<StudentProfile> findByUser(User user);

    boolean existsByUser(User user);
}
