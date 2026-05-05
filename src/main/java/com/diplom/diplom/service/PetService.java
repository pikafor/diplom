package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.PetResponse;
import com.diplom.diplom.entity.User;

public interface PetService {

    PetResponse getPet(User user);

    void interact(User user, String action);

    void updatePetDaily(User user);
}