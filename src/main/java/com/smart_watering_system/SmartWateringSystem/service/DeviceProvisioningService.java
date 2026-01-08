package com.smart_watering_system.SmartWateringSystem.service;

import com.smart_watering_system.SmartWateringSystem.dto.request.DeviceCredentialsCreationRequest;
import com.smart_watering_system.SmartWateringSystem.dto.response.DeviceCredentialsCreationResponse;
import com.smart_watering_system.SmartWateringSystem.entity.DeviceSecret;
import com.smart_watering_system.SmartWateringSystem.enums.ErrorCode;
import com.smart_watering_system.SmartWateringSystem.exception.AppException;
import com.smart_watering_system.SmartWateringSystem.repository.DeviceSecretRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DeviceProvisioningService {
    DeviceSecretRepository deviceSecretRepository;

    @NonFinal
    @Value("${device-secret.secretKey}")
    String SECRET_KEY;

    // For admin
    public DeviceCredentialsCreationResponse createDeviceCredentials(DeviceCredentialsCreationRequest request) {
        String deviceId = request.getDeviceId();
        log.info("device id = {}", deviceId);

        if (deviceSecretRepository.existsByDeviceId(deviceId)) {
            throw new AppException(ErrorCode.DEVICE_EXISTED);
        }

        String plainDeviceSecret = generateDeviceSecret();
        String hashedDeviceSecret = Hex.encodeHexString(new HmacUtils(HmacAlgorithms.HMAC_SHA_256, SECRET_KEY)
                .hmac(plainDeviceSecret));

        DeviceSecret deviceSecret = DeviceSecret.builder()
                .deviceId(deviceId)
                .secret(hashedDeviceSecret)
                .build();
        deviceSecretRepository.save(deviceSecret);

        return DeviceCredentialsCreationResponse.builder()
                .deviceId(deviceId)
                .secret(plainDeviceSecret)
                .build();
    }

    private String generateDeviceSecret() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);

            SecretKey secretKey = keyGen.generateKey();
            byte[] keyBytes = secretKey.getEncoded();

            StringBuilder hex = new StringBuilder(keyBytes.length * 2);
            for(byte b: keyBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Cannot generate AES-256 key", e);
        }
    }
}
