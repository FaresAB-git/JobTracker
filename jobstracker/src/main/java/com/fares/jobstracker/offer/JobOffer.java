package com.fares.jobstracker.offer;

import com.fares.jobstracker.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "job_offers")
@Getter @Setter
@NoArgsConstructor
public class JobOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferSource source;

    // identifiant France Travail, null pour une offre saisie à la main
    private String externalId;

    @Column(nullable = false)
    private String title;

    private String company;

    private String location;

    private String contractType;

    private String salary;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String sourceUrl;

    private boolean favorite;

    private boolean archived;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
