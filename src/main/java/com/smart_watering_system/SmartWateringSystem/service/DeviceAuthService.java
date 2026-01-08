package com.smart_watering_system.SmartWateringSystem.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.smart_watering_system.SmartWateringSystem.dto.request.DeviceTokenRequest;
import com.smart_watering_system.SmartWateringSystem.dto.response.DeviceTokenResponse;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DeviceAuthService {
    DeviceSecretRepository deviceSecretRepository;

    @NonFinal
    @Value("${jwt.device.signerKey}")
    String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.device.duration}")
    long duration;

    @NonFinal
    @Value("${device-secret.secretKey}")
    String SECRET_KEY;

    public DeviceTokenResponse login(DeviceTokenRequest request) {
        DeviceSecret deviceSecret = deviceSecretRepository.findByDeviceId(request.getDeviceId()).orElseThrow(
                () -> new AppException(ErrorCode.INVALID_DEVICE_CREDENTIALS)
        );

        String hashedDeviceSecret = Hex.encodeHexString(new HmacUtils(HmacAlgorithms.HMAC_SHA_256, SECRET_KEY)
                .hmac(request.getSecret()));
        if (!hashedDeviceSecret.equals(deviceSecret.getSecret())) {
            throw new AppException(ErrorCode.INVALID_DEVICE_CREDENTIALS);
        }

        String token = generateDeviceToken(deviceSecret.getDeviceId(), duration);

        return DeviceTokenResponse.builder()
                .token(token)
                .expiresIn(duration * 1000) // đơn vị millisecond
                .build();
    }



    private String generateDeviceToken(String deviceId, long duration) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(deviceId)
                .issuer("smart-watering")
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(duration, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
        } catch (JOSEException e) {
            log.error("Cannot create token: ", e);
            throw new RuntimeException(e);
        }

        return jwsObject.serialize();
    }
}
