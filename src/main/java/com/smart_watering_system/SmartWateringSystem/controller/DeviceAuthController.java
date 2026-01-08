package com.smart_watering_system.SmartWateringSystem.controller;

import com.smart_watering_system.SmartWateringSystem.dto.request.DeviceTokenRequest;
import com.smart_watering_system.SmartWateringSystem.dto.response.ApiResponse;
import com.smart_watering_system.SmartWateringSystem.dto.response.DeviceTokenResponse;
import com.smart_watering_system.SmartWateringSystem.service.DeviceAuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/device-auth")
public class DeviceAuthController {
    DeviceAuthService deviceAuthService;

    @PostMapping
    ApiResponse<DeviceTokenResponse> login(@RequestBody DeviceTokenRequest request) {
        return ApiResponse.<DeviceTokenResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .data(deviceAuthService.login(request))
                .build();
    }
}
