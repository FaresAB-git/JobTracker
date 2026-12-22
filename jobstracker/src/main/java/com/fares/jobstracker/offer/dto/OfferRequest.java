package com.fares.jobstracker.offer.dto;

import com.fares.jobstracker.offer.OfferSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OfferRequest(
        @NotNull
        OfferSource source,

        @NotBlank @Size(max = 255)
        String title,

        @Size(max = 255)
        String company,

        @Size(max = 255)
        String location,

        @Size(max = 50)
        String contractType,

        @Size(max = 100)
        String salary,

        String description,

        @Size(max = 1000)
        String sourceUrl
) {}
