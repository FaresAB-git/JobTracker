package com.fares.jobstracker.offer.dto;

import com.fares.jobstracker.offer.JobOffer;
import com.fares.jobstracker.offer.OfferSource;

import java.time.Instant;

public record OfferResponse(
        Long id,
        OfferSource source,
        String externalId,
        String title,
        String company,
        String location,
        String contractType,
        String salary,
        String description,
        String sourceUrl,
        boolean favorite,
        boolean archived,
        Instant createdAt,
        Instant updatedAt
) {
    public static OfferResponse from(JobOffer offer) {
        return new OfferResponse(
                offer.getId(),
                offer.getSource(),
                offer.getExternalId(),
                offer.getTitle(),
                offer.getCompany(),
                offer.getLocation(),
                offer.getContractType(),
                offer.getSalary(),
                offer.getDescription(),
                offer.getSourceUrl(),
                offer.isFavorite(),
                offer.isArchived(),
                offer.getCreatedAt(),
                offer.getUpdatedAt()
        );
    }
}
