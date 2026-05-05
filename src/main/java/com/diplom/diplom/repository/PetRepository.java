package com.diplom.diplom.repository;

import com.diplom.diplom.entity.Pet;
import com.diplom.diplom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PetRepository extends JpaRepository<Pet, Long> {
    Optional<Pet> findByUser(User user);
}