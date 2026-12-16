package org.mediaportal.cms.podcast;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mediaportal.cms.web.ApiException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository repository;

    @InjectMocks
    private PodcastService service;

    private Podcast podcast;

    @BeforeEach
    void setUp() {
        podcast = new Podcast("Название");
        ReflectionTestUtils.setField(podcast, "id", 7L);
        podcast.addEpisode(1, "Первый", "https://example.com/1.mp3", 60);
        podcast.addEpisode(2, "Второй", "https://example.com/2.mp3", 120);
        when(repository.findForWrite(7L)).thenReturn(Optional.of(podcast));
    }

    @Test
    void replacesEpisodesAndKeepsExistingEpisodeWithMatchingNumber() {
        PodcastEpisode existing = podcast.getEpisodes().get(1);
        PodcastRequest request = new PodcastRequest("Новый сезон", List.of(
                new PodcastRequest.Episode(3, "Третий", "https://example.com/3.mp3", 180),
                new PodcastRequest.Episode(2, "Обновлённый второй", "https://example.com/2.mp3", 130)));

        PodcastResponse response = service.update(7L, request);

        assertThat(podcast.getEpisodes()).contains(existing);
        assertThat(existing.getTitle()).isEqualTo("Обновлённый второй");
        assertThat(response.title()).isEqualTo("Новый сезон");
        assertThat(response.episodes()).extracting(PodcastResponse.Episode::number).containsExactly(2, 3);
    }

    @Test
    void rejectsDuplicateNumbersWithoutChangingPodcast() {
        PodcastRequest request = new PodcastRequest("Новый сезон", List.of(
                new PodcastRequest.Episode(2, "Повтор", "https://example.com/a.mp3", 120),
                new PodcastRequest.Episode(2, "Повтор", "https://example.com/b.mp3", 90)));

        ApiException error = assertThrows(ApiException.class, () -> service.update(7L, request));

        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(podcast.getTitle()).isEqualTo("Название");
        assertThat(podcast.getEpisodes()).extracting(PodcastEpisode::getNumber).containsExactly(1, 2);
    }
}
