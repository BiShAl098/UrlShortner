package org.qalambit.urlshortner.repository;

import org.qalambit.urlshortner.entity.Urls;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UrlRepository extends JpaRepository<Urls, Long> {

}
