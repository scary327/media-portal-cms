package org.mediaportal.cms.podcast;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "podcasts")
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<PodcastEpisode> episodes = new ArrayList<>();

    protected Podcast() {
    }

    Podcast(String title) {
        this.title = title;
    }

    void setTitle(String title) {
        this.title = title;
    }

    void addEpisode(int number, String title, String audioUrl, int durationSeconds) {
        episodes.add(new PodcastEpisode(this, number, title, audioUrl, durationSeconds));
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    List<PodcastEpisode> getEpisodes() {
        return episodes;
    }
}
