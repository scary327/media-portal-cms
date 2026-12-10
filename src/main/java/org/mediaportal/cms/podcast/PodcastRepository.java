package org.mediaportal.cms.podcast;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAllByOrderByIdAsc();

    // Serialize writes to the episode list for the same podcast.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select podcast from Podcast podcast where podcast.id = :id")
    Optional<Podcast> findForWrite(@Param("id") long id);
}
