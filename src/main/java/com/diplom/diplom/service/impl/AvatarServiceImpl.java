package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.AvatarResponse;
import com.diplom.diplom.entity.Avatar;
import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.AvatarRepository;
import com.diplom.diplom.repository.ShopItemRepository;
import com.diplom.diplom.repository.UserInventoryRepository;
import com.diplom.diplom.service.AvatarService;
import com.diplom.diplom.service.GamificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AvatarServiceImpl implements AvatarService {

    private final AvatarRepository avatarRepository;
    private final UserInventoryRepository userInventoryRepository;
    private final ShopItemRepository shopItemRepository;
    private final GamificationService gamificationService;

    @Override
    @Transactional(readOnly = true)
    public AvatarResponse getAvatar(User user) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseGet(() -> createAvatar(user));

        int nextLevelXp = avatar.getAvatarLevel() * 50;
        int progressPercent = nextLevelXp > 0 ? (avatar.getAvatarXp() * 100) / nextLevelXp : 0;

        return AvatarResponse.builder()
                .avatarType(avatar.getAvatarType())
                .avatarName(avatar.getAvatarName())
                .avatarLevel(avatar.getAvatarLevel())
                .avatarXp(avatar.getAvatarXp())
                .nextLevelXp(nextLevelXp)
                .progressPercent(progressPercent)
                .equipment(avatar.getEquipment())
                .skinColor(avatar.getSkinColor())
                .hairStyle(avatar.getHairStyle())
                .hairColor(avatar.getHairColor())
                .winsCount(avatar.getWinsCount())
                .streakDays(avatar.getStreakDays())
                .equippedWeapon(avatar.getEquippedWeapon())
                .equippedHelmet(avatar.getEquippedHelmet())
                .equippedArmor(avatar.getEquippedArmor())
                .equippedAccessory(avatar.getEquippedAccessory())
                .build();
    }

    @Override
    @Transactional
    public void equipItem(User user, String itemCode) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseGet(() -> createAvatar(user));

        // Проверяем, есть ли предмет в инвентаре
        boolean hasItem = userInventoryRepository.existsByUserAndItemCode(user, itemCode);
        if (!hasItem) {
            throw new RuntimeException("Item not found in inventory: " + itemCode);
        }

        // Получаем предмет из базы
        ShopItem item = shopItemRepository.findByCode(itemCode)
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemCode));

        // Экипируем предмет в зависимости от типа
        switch (item.getItemType()) {
            case AVATAR_SKIN:
                // Для скинов аватара
                avatar.setEquipment(updateEquipmentField(avatar.getEquipment(), "skin", itemCode));
                break;
            case WEAPON:
                avatar.setEquippedWeapon(itemCode);
                break;
            case ARMOR:
                avatar.setEquippedArmor(itemCode);
                break;
            case HELMET:
                avatar.setEquippedHelmet(itemCode);
                break;
            case ACCESSORY:
                avatar.setEquippedAccessory(itemCode);
                break;
            case POWERUP:
                // Для бустов и усилений (не экипируются, а активируются)
                throw new RuntimeException("Powerups cannot be equipped, they are activated");
            case PET_SKIN:
                // Для скинов питомца (можно хранить в отдельном поле)
                avatar.setEquipment(updateEquipmentField(avatar.getEquipment(), "pet_skin", itemCode));
                break;
            case THEME:
                // Для тем оформления
                avatar.setEquipment(updateEquipmentField(avatar.getEquipment(), "theme", itemCode));
                break;
            case EMOTE:
                // Для эмоций (можно хранить в отдельном списке)
                avatar.setEquipment(updateEquipmentField(avatar.getEquipment(), "emote", itemCode));
                break;
            case BACKGROUND:
                // Для фонов
                avatar.setEquipment(updateEquipmentField(avatar.getEquipment(), "background", itemCode));
                break;
            default:
                avatar.setEquippedAccessory(itemCode);
                break;
        }

        avatarRepository.save(avatar);
        log.info("User {} equipped item: {}", user.getUsername(), itemCode);
    }

    @Override
    @Transactional
    public void unequipItem(User user, String itemCode) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Avatar not found"));

        ShopItem item = shopItemRepository.findByCode(itemCode)
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemCode));

        switch (item.getItemType()) {
            case AVATAR_SKIN:
                avatar.setEquipment(removeEquipmentField(avatar.getEquipment(), "skin"));
                break;
            case WEAPON:
                avatar.setEquippedWeapon(null);
                break;
            case ARMOR:
                avatar.setEquippedArmor(null);
                break;
            case HELMET:
                avatar.setEquippedHelmet(null);
                break;
            case ACCESSORY:
                avatar.setEquippedAccessory(null);
                break;
            case POWERUP:
                // Powerups не снимаются, они активируются
                throw new RuntimeException("Powerups cannot be unequipped");
            case PET_SKIN:
                avatar.setEquipment(removeEquipmentField(avatar.getEquipment(), "pet_skin"));
                break;
            case THEME:
                avatar.setEquipment(removeEquipmentField(avatar.getEquipment(), "theme"));
                break;
            case EMOTE:
                avatar.setEquipment(removeEquipmentField(avatar.getEquipment(), "emote"));
                break;
            case BACKGROUND:
                avatar.setEquipment(removeEquipmentField(avatar.getEquipment(), "background"));
                break;
            default:
                avatar.setEquippedAccessory(null);
                break;
        }

        avatarRepository.save(avatar);
        log.info("User {} unequipped item: {}", user.getUsername(), itemCode);
    }

    @Override
    @Transactional
    public void customize(User user, String skinColor, String hairStyle, String hairColor) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseGet(() -> createAvatar(user));

        if (skinColor != null) avatar.setSkinColor(skinColor);
        if (hairStyle != null) avatar.setHairStyle(hairStyle);
        if (hairColor != null) avatar.setHairColor(hairColor);

        avatarRepository.save(avatar);
        log.info("User {} customized avatar", user.getUsername());
    }

    @Override
    @Transactional
    public void updateAvatarStats(User user, int completedTasks) {
        Avatar avatar = avatarRepository.findByUser(user)
                .orElseGet(() -> createAvatar(user));

        avatar.setWinsCount(avatar.getWinsCount() + completedTasks);
        avatarRepository.save(avatar);
    }

    private Avatar createAvatar(User user) {
        Avatar avatar = new Avatar();
        avatar.setUser(user);
        avatar.setAvatarType("warrior");
        avatar.setAvatarName(user.getUsername());
        avatar.setAvatarLevel(1);
        avatar.setAvatarXp(0);
        avatar.setWinsCount(0);
        avatar.setStreakDays(0);
        return avatarRepository.save(avatar);
    }

    private String updateEquipmentField(String equipment, String field, String value) {
        Map<String, String> equipmentMap = parseEquipment(equipment);
        equipmentMap.put(field, value);
        return serializeEquipment(equipmentMap);
    }

    private String removeEquipmentField(String equipment, String field) {
        Map<String, String> equipmentMap = parseEquipment(equipment);
        equipmentMap.remove(field);
        return serializeEquipment(equipmentMap);
    }

    private Map<String, String> parseEquipment(String equipment) {
        Map<String, String> map = new HashMap<>();
        if (equipment != null && !equipment.isEmpty()) {
            try {
                // Простой парсинг JSON, можно заменить на ObjectMapper
                String cleaned = equipment.replace("{", "").replace("}", "").replace("\"", "");
                for (String pair : cleaned.split(",")) {
                    String[] kv = pair.split(":");
                    if (kv.length == 2) {
                        map.put(kv[0].trim(), kv[1].trim());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to parse equipment: {}", equipment);
            }
        }
        return map;
    }

    private String serializeEquipment(Map<String, String> map) {
        if (map.isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }
}