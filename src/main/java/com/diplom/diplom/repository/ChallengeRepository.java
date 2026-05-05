package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ChallengeRepository extends JpaRepository<Challenge, Long> {
    List<Challenge> findByChallengeTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Challenge.ChallengeType type, LocalDate date, LocalDate date2);
}