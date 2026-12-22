package com.fares.jobstracker.offer.dto;

import jakarta.validation.constraints.NotNull;

public record ArchiveRequest(@NotNull Boolean archived) {}
