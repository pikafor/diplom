package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.PetResponse;
import com.diplom.diplom.entity.Pet;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.PetRepository;
import com.diplom.diplom.service.GamificationService;
import com.diplom.diplom.service.PetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetServiceImpl implements PetService {

    private final PetRepository petRepository;
    private final GamificationService gamificationService;

    @Override
    @Transactional(readOnly = true)
    public PetResponse getPet(User user) {
        Pet pet = petRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        int nextLevelXp = pet.getLevel() * 100;
        boolean needsAttention = pet.getHappiness() < 30 || pet.getEnergy() < 30;

        return PetResponse.builder()
                .petType(pet.getPetType())
                .petName(pet.getPetName())
                .happiness(pet.getHappiness())
                .energy(pet.getEnergy())
                .level(pet.getLevel())
                .xp(pet.getXp())
                .nextLevelXp(nextLevelXp)
                .accessories(pet.getAccessories())
                .needsAttention(needsAttention)
                .build();
    }

    @Override
    @Transactional
    public void interact(User user, String action) {
        Pet pet = petRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        switch (action.toLowerCase()) {
            case "feed":
                pet.setHappiness(Math.min(100, pet.getHappiness() + 20));
                pet.setEnergy(Math.min(100, pet.getEnergy() + 10));
                pet.setLastFedAt(LocalDateTime.now());
                gamificationService.addXp(user, 5, "PET_FEED");
                break;

            case "play":
                pet.setHappiness(Math.min(100, pet.getHappiness() + 15));
                pet.setEnergy(Math.max(0, pet.getEnergy() - 5));
                pet.setLastPlayedAt(LocalDateTime.now());
                gamificationService.addXp(user, 10, "PET_PLAY");
                break;

            case "pet":
                pet.setHappiness(Math.min(100, pet.getHappiness() + 10));
                gamificationService.addCoins(user, 2, "PET_PET");
                break;

            case "walk":
                pet.setHappiness(Math.min(100, pet.getHappiness() + 25));
                pet.setEnergy(Math.max(0, pet.getEnergy() - 15));
                gamificationService.addXp(user, 15, "PET_WALK");
                gamificationService.addCoins(user, 5, "PET_WALK");
                break;

            default:
                throw new RuntimeException("Unknown action: " + action);
        }

        // Обновляем XP питомца
        pet.setXp(pet.getXp() + 5);
        checkPetLevelUp(pet);

        petRepository.save(pet);
        log.info("User {} interacted with pet: {}", user.getUsername(), action);
    }

    @Override
    @Transactional
    public void updatePetDaily(User user) {
        Pet pet = petRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Pet not found"));

        // Ежедневное уменьшение показателей
        pet.setHappiness(Math.max(0, pet.getHappiness() - 5));
        pet.setEnergy(Math.max(0, pet.getEnergy() - 3));

        if (pet.getHappiness() <= 0 || pet.getEnergy() <= 0) {
            log.warn("Pet for user {} is in critical condition!", user.getUsername());
        }

        petRepository.save(pet);
    }

    private void checkPetLevelUp(Pet pet) {
        int xpForNextLevel = pet.getLevel() * 100;
        while (pet.getXp() >= xpForNextLevel) {
            pet.setXp(pet.getXp() - xpForNextLevel);
            pet.setLevel(pet.getLevel() + 1);
            xpForNextLevel = pet.getLevel() * 100;
        }
    }
}