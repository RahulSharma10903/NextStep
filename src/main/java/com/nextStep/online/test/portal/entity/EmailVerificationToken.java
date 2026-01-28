package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.VerificationTokenStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EmailVerificationToken extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String email;
    @Column(unique = true, nullable = false)
    private String token;
    @Enumerated(value = EnumType.STRING)
    private VerificationTokenStatus tokenStatus = VerificationTokenStatus.SENT;
}
