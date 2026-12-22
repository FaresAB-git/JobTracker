package com.fares.jobstracker.offer;

import com.fares.jobstracker.common.exception.BadRequestException;

public class InvalidOfferSourceException extends BadRequestException {
    public InvalidOfferSourceException() {
        super("Une offre France Travail s'importe depuis la recherche, elle ne se crée pas à la main");
    }
}
