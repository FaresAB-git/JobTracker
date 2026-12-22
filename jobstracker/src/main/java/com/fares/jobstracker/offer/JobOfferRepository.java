package com.fares.jobstracker.offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface JobOfferRepository extends JpaRepository<JobOffer, Long> {

    Optional<JobOffer> findByIdAndUserId(Long id, Long userId);

    @Query("""
            select o from JobOffer o
            where o.user.id = :userId
              and (:source is null or o.source = :source)
              and (:favorite is null or o.favorite = :favorite)
              and o.archived = :archived
              and (lower(o.title) like :search or lower(o.company) like :search)
            """)
    Page<JobOffer> search(@Param("userId") Long userId,
                          @Param("source") OfferSource source,
                          @Param("favorite") Boolean favorite,
                          @Param("archived") boolean archived,
                          @Param("search") String search,
                          Pageable pageable);
}
