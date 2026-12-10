package org.mediaportal.cms.podcast;

import java.util.Comparator;
import java.util.List;

public record PodcastResponse(long id, String title, List<Episode> episodes) {

    static PodcastResponse from(Podcast podcast) {
        List<Episode> episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(PodcastEpisode::getNumber))
                .map(episode -> new Episode(episode.getNumber(), episode.getTitle(),
                        episode.getAudioUrl(), episode.getDurationSeconds()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }

    public record Episode(int number, String title, String audioUrl, int durationSeconds) {
    }
}
