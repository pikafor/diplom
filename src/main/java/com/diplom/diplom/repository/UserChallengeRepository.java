package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Challenge;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserChallengeRepository extends JpaRepository<UserChallenge, Long> {
    List<UserChallenge> findByUser(User user);
    Optional<UserChallenge> findByUserAndChallenge(User user, Challenge challenge);
}