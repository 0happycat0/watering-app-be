package com.smart_watering_system.SmartWateringSystem.repository;

import com.smart_watering_system.SmartWateringSystem.entity.DeviceSecret;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceSecretRepository extends JpaRepository<DeviceSecret, String> {
    Optional<DeviceSecret> findByDeviceId(String deviceId);

    boolean existsByDeviceId(String deviceId);
}
