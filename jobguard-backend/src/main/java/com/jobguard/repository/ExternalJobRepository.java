package com.jobguard.repository;

import com.jobguard.entity.ExternalJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExternalJobRepository extends JpaRepository<ExternalJob, Long> {
    List<ExternalJob> findByUserIdOrderBySubmittedAtDesc(Long userId);
    Optional<ExternalJob> findByIdAndUserId(Long id, Long userId);

    @Query("select count(e) from ExternalJob e where e.id <> :id and "
            + "((:url <> '' and e.jobUrl = :url) "
            + " or (lower(e.companyName) = lower(:company) and lower(e.jobTitle) = lower(:title)))")
    long countDuplicates(@Param("id") Long id, @Param("url") String url,
                         @Param("company") String company, @Param("title") String title);

    @Query("select e.jobSource, count(e) from ExternalJob e group by e.jobSource")
    List<Object[]> countBySource();
}
