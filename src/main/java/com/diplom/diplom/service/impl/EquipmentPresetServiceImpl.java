package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.request.EquipmentPresetRequest;
import com.diplom.diplom.dto.response.EquipmentPresetResponse;
import com.diplom.diplom.entity.EquipmentPreset;
import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.EquipmentPresetRepository;
import com.diplom.diplom.repository.ShopItemRepository;
import com.diplom.diplom.service.EquipmentPresetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EquipmentPresetServiceImpl implements EquipmentPresetService {
    
    private final EquipmentPresetRepository presetRepository;
    private final ShopItemRepository shopItemRepository;
    
    @Override
    @Transactional
    public EquipmentPresetResponse createPreset(User user, EquipmentPresetRequest request) {
        // Проверяем уникальность имени
        if (presetRepository.existsByName(user, request.getName())) {
            throw new RuntimeException("Preset with this name already exists");
        }
        
        // Проверяем, что предметы есть в инвентаре пользователя
        validateUserInventory(user, request);
        
        EquipmentPreset preset = new EquipmentPreset();
        preset.setUser(user);
        preset.setName(request.getName());
        preset.setWeaponCode(request.getWeaponCode());
        preset.setArmorCode(request.getArmorCode());
        preset.setHelmetCode(request.getHelmetCode());
        preset.setAccessoryCode(request.getAccessoryCode());
        preset.setIsActive(false); // По умолчанию не активен
        
        EquipmentPreset saved = presetRepository.save(preset);
        log.info("Created equipment preset '{}' for user {}", request.getName(), user.getUsername());
        
        return mapToResponse(saved, false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<EquipmentPresetResponse> getAllPresets(User user) {
        List<EquipmentPreset> presets = presetRepository.findByUser(user);
        return presets.stream()
                .map(p -> mapToResponse(p, p.getIsActive()))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public EquipmentPresetResponse getActivePreset(User user) {
        return presetRepository.findActivePreset(user)
                .map(preset -> mapToResponse(preset, true))
                .orElse(null);
    }
    
    @Override
    @Transactional
    public void activatePreset(User user, Long presetId) {
        EquipmentPreset preset = presetRepository.findByUserAndId(user, presetId)
                .orElseThrow(() -> new RuntimeException("Preset not found"));
        
        // Деактивируем все пресеты пользователя
        List<EquipmentPreset> userPresets = presetRepository.findByUser(user);
        for (EquipmentPreset p : userPresets) {
            p.setIsActive(false);
        }
        presetRepository.saveAll(userPresets);
        
        // Активируем выбранный
        preset.setIsActive(true);
        presetRepository.save(preset);
        
        // Экипируем предметы из пресета
        equipPresetItems(user, preset);
        
        log.info("Activated preset '{}' for user {}", preset.getName(), user.getUsername());
    }
    
    @Override
    @Transactional
    public void deletePreset(User user, Long presetId) {
        EquipmentPreset preset = presetRepository.findByUserAndId(user, presetId)
                .orElseThrow(() -> new RuntimeException("Preset not found"));
        
        presetRepository.delete(preset);
        log.info("Deleted preset '{}' for user {}", preset.getName(), user.getUsername());
    }
    
    private void validateUserInventory(User user, EquipmentPresetRequest request) {
        // TODO: Проверить, что предметы есть у пользователя
        // Это можно сделать через UserInventoryRepository
    }
    
    private void equipPresetItems(User user, EquipmentPreset preset) {
        // Логика экипировки предметов из пресета
        // Вызывает AvatarService.equipItem для каждого предмета
    }
    
    private EquipmentPresetResponse mapToResponse(EquipmentPreset preset, Boolean isActive) {
        return EquipmentPresetResponse.builder()
                .id(preset.getId())
                .name(preset.getName())
                .weaponCode(preset.getWeaponCode())
                .armorCode(preset.getArmorCode())
                .helmetCode(preset.getHelmetCode())
                .accessoryCode(preset.getAccessoryCode())
                .createdAt(preset.getCreatedAt())
                .isActive(isActive)
                .build();
    }
}
