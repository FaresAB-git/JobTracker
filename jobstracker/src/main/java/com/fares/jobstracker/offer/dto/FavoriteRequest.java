package com.fares.jobstracker.offer.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(@NotNull Boolean favorite) {}
