package com.afridi.blooddonorfinder.model;

import com.afridi.blooddonorfinder.enums.Availability;
import com.afridi.blooddonorfinder.enums.BloodGroup;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "donor_profiles")
@Getter
@Setter
public class DonorProfile extends BaseEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID id;

    @OneToOne
    (fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", nullable = false, length = 20)
    private BloodGroup bloodGroup;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Availability availability = Availability.NOT_AVAILABLE;

    private Double latitude;

    private Double longitude;

    @Column(name = "location_updated_at")
    private Instant locationUpdatedAt;
}