package com.nextStep.online.test.portal.entity;

import com.nextStep.online.test.portal.enums.ActiveStatus;
import com.nextStep.online.test.portal.enums.VerificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Candidate extends BaseEntity {
    @Column(nullable = false)
    private String name;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(unique = true, nullable = false)
    private String mobileNumber;
    @Column(nullable = false)
    private String collegeName;
    @Column(nullable = false)
    private String degreeName;
    @Column(nullable = false)
    private String city;
    @Enumerated(value = EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.NOT_VERIFIED;
    @Enumerated(value = EnumType.STRING)
    private ActiveStatus activeStatus = ActiveStatus.IN_ACTIVE;
}
