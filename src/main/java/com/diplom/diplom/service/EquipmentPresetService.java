package com.diplom.diplom.service;

import com.diplom.diplom.dto.request.EquipmentPresetRequest;
import com.diplom.diplom.dto.response.EquipmentPresetResponse;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface EquipmentPresetService {
    
    EquipmentPresetResponse createPreset(User user, EquipmentPresetRequest request);
    
    List<EquipmentPresetResponse> getAllPresets(User user);
    
    EquipmentPresetResponse getActivePreset(User user);
    
    void activatePreset(User user, Long presetId);
    
    void deletePreset(User user, Long presetId);
}
