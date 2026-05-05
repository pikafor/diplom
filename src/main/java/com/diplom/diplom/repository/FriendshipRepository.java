package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Friendship;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    List<Friendship> findByUserAndStatus(User user, Friendship.FriendshipStatus status);
    List<Friendship> findByFriendAndStatus(User friend, Friendship.FriendshipStatus status);
    Optional<Friendship> findByUserAndFriend(User user, User friend);
}