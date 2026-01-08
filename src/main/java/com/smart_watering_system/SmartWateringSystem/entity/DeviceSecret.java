package com.smart_watering_system.SmartWateringSystem.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "device_secret",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"device_id", "secret"})
        }
)
public class DeviceSecret {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(name = "device_id")
    String deviceId;

    String secret;


}
