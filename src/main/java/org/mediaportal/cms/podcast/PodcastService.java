package org.mediaportal.cms.podcast;

import org.mediaportal.cms.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PodcastService {

    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    public List<PodcastResponse> findAll() {
        return repository.findAllByOrderByIdAsc().stream().map(PodcastResponse::from).toList();
    }

    public PodcastResponse findById(long id) {
        return PodcastResponse.from(repository.findById(id).orElseThrow(() -> notFound(id)));
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast(request.title());
        replaceEpisodes(podcast, request.episodes());
        return PodcastResponse.from(repository.save(podcast));
    }

    @Transactional
    public PodcastResponse update(long id, PodcastRequest request) {
        Podcast podcast = getForWrite(id);
        replaceEpisodes(podcast, request.episodes());
        podcast.setTitle(request.title());
        return PodcastResponse.from(podcast);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(getForWrite(id));
    }

    private Podcast getForWrite(long id) {
        return repository.findForWrite(id).orElseThrow(() -> notFound(id));
    }

    private static ApiException notFound(long id) {
        return ApiException.notFound("Подкаст с идентификатором " + id + " отсутствует");
    }

    private static void replaceEpisodes(Podcast podcast, List<PodcastRequest.Episode> requested) {
        Map<Integer, PodcastRequest.Episode> remaining = new LinkedHashMap<>();
        int index = 0;
        for (PodcastRequest.Episode episode : requested) {
            if (remaining.putIfAbsent(episode.number(), episode) != null) {
                throw ApiException.invalidField("episodes[" + index + "].number",
                        "Номер эпизода должен быть уникальным в подкасте");
            }
            index++;
        }

        podcast.getEpisodes().removeIf(episode -> !remaining.containsKey(episode.getNumber()));
        for (PodcastEpisode episode : podcast.getEpisodes()) {
            PodcastRequest.Episode data = remaining.remove(episode.getNumber());
            episode.update(data.title(), data.audioUrl(), data.durationSeconds());
        }
        for (PodcastRequest.Episode episode : remaining.values()) {
            podcast.addEpisode(episode.number(), episode.title(), episode.audioUrl(), episode.durationSeconds());
        }
    }
}
