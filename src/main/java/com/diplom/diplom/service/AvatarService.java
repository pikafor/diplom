package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.AvatarResponse;
import com.diplom.diplom.entity.User;

public interface AvatarService {

    AvatarResponse getAvatar(User user);

    void equipItem(User user, String itemCode);

    void unequipItem(User user, String itemCode);

    void customize(User user, String skinColor, String hairStyle, String hairColor);

    void updateAvatarStats(User user, int completedTasks);
}