package org.mediaportal.cms.video;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository repository;

    @InjectMocks
    private VideoService service;

    @Test
    void mapsSavedVideoToResponse() {
        when(repository.save(any(Video.class))).thenAnswer(invocation -> {
            Video video = invocation.getArgument(0);
            ReflectionTestUtils.setField(video, "id", 4L);
            return video;
        });

        VideoResponse response = service.create(new VideoRequest("Репортаж", "https://example.com/video.mp4", 90));

        assertThat(response).isEqualTo(new VideoResponse(4L, "Репортаж", "https://example.com/video.mp4", 90));
    }

    @Test
    void deletesTheRequestedVideo() {
        Video video = new Video("Репортаж", "https://example.com/video.mp4", 90);
        when(repository.findById(4L)).thenReturn(Optional.of(video));

        service.delete(4L);

        verify(repository).delete(video);
    }
}
