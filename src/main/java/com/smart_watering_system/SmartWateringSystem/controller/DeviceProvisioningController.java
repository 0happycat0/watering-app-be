package com.smart_watering_system.SmartWateringSystem.controller;

import com.smart_watering_system.SmartWateringSystem.dto.request.DeviceCredentialsCreationRequest;
import com.smart_watering_system.SmartWateringSystem.dto.response.ApiResponse;
import com.smart_watering_system.SmartWateringSystem.dto.response.DeviceCredentialsCreationResponse;
import com.smart_watering_system.SmartWateringSystem.service.DeviceProvisioningService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/device-provisioning")
public class DeviceProvisioningController {
    DeviceProvisioningService deviceProvisioningService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    ApiResponse<DeviceCredentialsCreationResponse> createDeviceCredentials(
            @RequestBody DeviceCredentialsCreationRequest request) {
        return ApiResponse.<DeviceCredentialsCreationResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .data(deviceProvisioningService.createDeviceCredentials(request))
                .build();
    }
}
