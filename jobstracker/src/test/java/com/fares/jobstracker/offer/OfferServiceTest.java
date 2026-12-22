package com.fares.jobstracker.offer;

import com.fares.jobstracker.offer.dto.OfferRequest;
import com.fares.jobstracker.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private JobOfferRepository offerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OfferService offerService;

    @Test
    void getById_offreDUnAutreUtilisateur_renvoie404() {
        when(offerRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThrows(OfferNotFoundException.class, () -> offerService.getById(1L, 10L));
    }

    @Test
    void create_offreFranceTravailALaMain_estRefusee() {
        OfferRequest request = new OfferRequest(OfferSource.FRANCE_TRAVAIL, "Dev Java",
                null, null, null, null, null, null);

        assertThrows(InvalidOfferSourceException.class, () -> offerService.create(1L, request));
        verify(offerRepository, never()).save(any());
    }
}
