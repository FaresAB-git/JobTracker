package com.fares.jobstracker.offer;

import com.fares.jobstracker.common.exception.NotFoundException;

public class OfferNotFoundException extends NotFoundException {
    public OfferNotFoundException() {
        super("Offre introuvable");
    }
}
