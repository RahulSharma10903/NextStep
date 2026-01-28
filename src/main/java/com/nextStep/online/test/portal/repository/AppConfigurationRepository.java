package com.nextStep.online.test.portal.repository;

import com.nextStep.online.test.portal.entity.AppConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppConfigurationRepository extends JpaRepository<AppConfiguration, Long> {
    Optional<AppConfiguration> findByConfigKey(String key);
}
