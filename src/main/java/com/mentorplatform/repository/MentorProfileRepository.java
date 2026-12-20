
package com.mentorplatform.repository;

import com.mentorplatform.entity.MentorProfile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface MentorProfileRepository
        extends JpaRepository<MentorProfile, UUID> {

    Optional<MentorProfile> findByUser(
            com.mentorplatform.entity.User user
    );

    boolean existsByUser(
            com.mentorplatform.entity.User user
    );

    // Find mentor profile using logged-in user's email
    Optional<MentorProfile> findByUser_Email(String email);

    // Search mentors by name, expertise and hourly rate
    @Query("""
        SELECT mp
        FROM MentorProfile mp
        JOIN mp.user u
        WHERE
            (
                :keyword IS NULL
                OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(mp.expertise) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND
            (
                :minRate IS NULL
                OR mp.hourlyRate >= :minRate
            )
            AND
            (
                :maxRate IS NULL
                OR mp.hourlyRate <= :maxRate
            )
        """)
    Page<MentorProfile> searchMentors(
            @Param("keyword") String keyword,
            @Param("minRate") BigDecimal minRate,
            @Param("maxRate") BigDecimal maxRate,
            Pageable pageable
    );
}
