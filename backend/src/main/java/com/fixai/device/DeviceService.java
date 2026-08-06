package com.fixai.device;

import com.fixai.device.dto.DeviceRequest;
import com.fixai.device.dto.DeviceResponse;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.User;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.repository.DeviceProfileRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceProfileRepository deviceProfileRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public DeviceResponse createDevice(DeviceRequest request) {
        User user = getCurrentUser();

        DeviceProfile deviceProfile = DeviceProfile.builder()
                .deviceType(request.getDeviceType())
                .brand(request.getBrand())
                .model(request.getModel())
                .purchaseYear(request.getPurchaseYear())
                .user(user)
                .build();

        DeviceProfile savedDevice = deviceProfileRepository.save(deviceProfile);
        return mapToResponse(savedDevice);
    }

    @Transactional(readOnly = true)
    public List<DeviceResponse> getUserDevices() {
        User user = getCurrentUser();
        List<DeviceProfile> devices = deviceProfileRepository.findByUserId(user.getId());
        return devices.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public DeviceResponse updateDevice(UUID deviceId, DeviceRequest request) {
        User user = getCurrentUser();
        DeviceProfile device = deviceProfileRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));

        if (!device.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this device");
        }

        device.setDeviceType(request.getDeviceType());
        device.setBrand(request.getBrand());
        device.setModel(request.getModel());
        device.setPurchaseYear(request.getPurchaseYear());

        DeviceProfile updatedDevice = deviceProfileRepository.save(device);
        return mapToResponse(updatedDevice);
    }

    public void deleteDevice(UUID deviceId) {
        User user = getCurrentUser();
        DeviceProfile device = deviceProfileRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));

        if (!device.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this device");
        }

        deviceProfileRepository.delete(device);
    }

    private DeviceResponse mapToResponse(DeviceProfile device) {
        return DeviceResponse.builder()
                .id(device.getId())
                .deviceType(device.getDeviceType())
                .brand(device.getBrand())
                .model(device.getModel())
                .purchaseYear(device.getPurchaseYear())
                .createdAt(device.getCreatedAt())
                .build();
    }
}
