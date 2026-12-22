package com.fares.jobstracker.offer;

import com.fares.jobstracker.common.dto.PageResponse;
import com.fares.jobstracker.offer.dto.ArchiveRequest;
import com.fares.jobstracker.offer.dto.FavoriteRequest;
import com.fares.jobstracker.offer.dto.OfferRequest;
import com.fares.jobstracker.offer.dto.OfferResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @GetMapping
    public PageResponse<OfferResponse> list(@AuthenticationPrincipal Long userId,
                                            @RequestParam(required = false) OfferSource source,
                                            @RequestParam(required = false) Boolean favorite,
                                            @RequestParam(defaultValue = "false") boolean archived,
                                            @RequestParam(required = false) String q,
                                            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                            Pageable pageable) {
        return offerService.list(userId, source, favorite, archived, q, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferResponse create(@AuthenticationPrincipal Long userId,
                                @Valid @RequestBody OfferRequest request) {
        return offerService.create(userId, request);
    }

    @GetMapping("/{id}")
    public OfferResponse get(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return offerService.getById(userId, id);
    }

    @PutMapping("/{id}")
    public OfferResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                @Valid @RequestBody OfferRequest request) {
        return offerService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        offerService.delete(userId, id);
    }

    @PatchMapping("/{id}/favorite")
    public OfferResponse setFavorite(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                     @Valid @RequestBody FavoriteRequest request) {
        return offerService.setFavorite(userId, id, request.favorite());
    }

    @PatchMapping("/{id}/archive")
    public OfferResponse setArchived(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                     @Valid @RequestBody ArchiveRequest request) {
        return offerService.setArchived(userId, id, request.archived());
    }
}
