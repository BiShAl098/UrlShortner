package org.qalambit.urlshortner.repository;

import org.qalambit.urlshortner.entity.Urls;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Urls, Long> {

    boolean existsByShortCode(String code);


    void deleteByRealUrl(String realUrl);

    boolean existsByOwnerAndRealUrl(Long id, String link);

    Optional<Urls> findByShortCodeAndOwnerId(String shortCode, Long ownerId);

    Optional<Urls> findByRealUrlAndOwnerId(String link, Long userId);
}
