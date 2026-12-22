package com.fares.jobstracker.offer;

import com.fares.jobstracker.common.dto.PageResponse;
import com.fares.jobstracker.offer.dto.OfferRequest;
import com.fares.jobstracker.offer.dto.OfferResponse;
import com.fares.jobstracker.user.User;
import com.fares.jobstracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final JobOfferRepository offerRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<OfferResponse> list(Long userId, OfferSource source, Boolean favorite,
                                            boolean archived, String q, Pageable pageable) {
        String search = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        Page<OfferResponse> page = offerRepository
                .search(userId, source, favorite, archived, search, pageable)
                .map(OfferResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public OfferResponse getById(Long userId, Long offerId) {
        return OfferResponse.from(findOffer(userId, offerId));
    }

    @Transactional
    public OfferResponse create(Long userId, OfferRequest request) {
        if (request.source() == OfferSource.FRANCE_TRAVAIL) {
            throw new InvalidOfferSourceException();
        }

        User user = userRepository.getReferenceById(userId);

        JobOffer offer = new JobOffer();
        offer.setUser(user);
        offer.setSource(request.source());
        copyFields(request, offer);

        return OfferResponse.from(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse update(Long userId, Long offerId, OfferRequest request) {
        JobOffer offer = findOffer(userId, offerId);

        // une offre importée reste une offre France Travail
        if (offer.getSource() != OfferSource.FRANCE_TRAVAIL) {
            if (request.source() == OfferSource.FRANCE_TRAVAIL) {
                throw new InvalidOfferSourceException();
            }
            offer.setSource(request.source());
        }
        copyFields(request, offer);

        return OfferResponse.from(offerRepository.saveAndFlush(offer));
    }

    @Transactional
    public void delete(Long userId, Long offerId) {
        offerRepository.delete(findOffer(userId, offerId));
    }

    @Transactional
    public OfferResponse setFavorite(Long userId, Long offerId, boolean favorite) {
        JobOffer offer = findOffer(userId, offerId);
        offer.setFavorite(favorite);
        return OfferResponse.from(offerRepository.saveAndFlush(offer));
    }

    @Transactional
    public OfferResponse setArchived(Long userId, Long offerId, boolean archived) {
        JobOffer offer = findOffer(userId, offerId);
        offer.setArchived(archived);
        return OfferResponse.from(offerRepository.saveAndFlush(offer));
    }

    private void copyFields(OfferRequest request, JobOffer offer) {
        offer.setTitle(request.title().trim());
        offer.setCompany(request.company());
        offer.setLocation(request.location());
        offer.setContractType(request.contractType());
        offer.setSalary(request.salary());
        offer.setDescription(request.description());
        offer.setSourceUrl(request.sourceUrl());
    }

    // renvoie 404 si l'offre n'existe pas ou appartient à un autre utilisateur
    private JobOffer findOffer(Long userId, Long offerId) {
        return offerRepository.findByIdAndUserId(offerId, userId)
                .orElseThrow(OfferNotFoundException::new);
    }
}
