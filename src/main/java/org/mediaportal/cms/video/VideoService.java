package org.mediaportal.cms.video;

import org.mediaportal.cms.web.ApiException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VideoService {

    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    public List<VideoResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(VideoResponse::from).toList();
    }

    public VideoResponse findById(long id) {
        return VideoResponse.from(getVideo(id));
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = new Video(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(repository.save(video));
    }

    @Transactional
    public VideoResponse update(long id, VideoRequest request) {
        Video video = getVideo(id);
        video.update(request.title(), request.url(), request.durationSeconds());
        return VideoResponse.from(video);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(getVideo(id));
    }

    private Video getVideo(long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Видео с идентификатором " + id + " отсутствует"));
    }
}
