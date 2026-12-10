package org.mediaportal.cms.podcast;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAllByOrderByIdAsc();
}
