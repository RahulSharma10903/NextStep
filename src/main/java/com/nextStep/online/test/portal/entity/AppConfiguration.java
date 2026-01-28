package com.nextStep.online.test.portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AppConfiguration extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String configKey;
    private String configValue;
}
