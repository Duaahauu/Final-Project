package com.rikkei.forum.modules.survey.repository;

import com.rikkei.forum.modules.survey.entity.UserSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSurveyRepository extends JpaRepository<UserSurvey, Long> {
    boolean existsByUserId(Long userId);
    Optional<UserSurvey> findByUserId(Long userId);
}