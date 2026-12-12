package org.qalambit.urlshortner.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.qalambit.urlshortner.entity.Urls;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Urls, Long> {

    @Query("""
        select u from Urls u
        where u.owner.id = :ownerId
          and lower(u.host) like lower(concat('%', :host, '%'))
        """)
    Page<Urls> searchByHost(@Param("ownerId") Long ownerId,
                            @Param("host") String host,
                            Pageable pageable);

    Page<Urls> findByOwnerId(Long ownerId, Pageable pageable);

    boolean existsByShortCode(String code);

    Optional<Urls> findByShortCode(String shortCode);

    void deleteByRealUrl(String realUrl);

    boolean existsByOwnerAndRealUrl(Long id, String link);

    Optional<Urls> findByShortCodeAndOwnerId(String shortCode, Long ownerId);

    Optional<Urls> findByRealUrlAndOwnerId(String link, Long userId);
}
