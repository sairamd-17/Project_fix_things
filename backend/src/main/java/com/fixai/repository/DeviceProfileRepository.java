package com.fixai.repository;

import com.fixai.domain.DeviceProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceProfileRepository extends JpaRepository<DeviceProfile, UUID> {
    List<DeviceProfile> findByUserId(UUID userId);
}
