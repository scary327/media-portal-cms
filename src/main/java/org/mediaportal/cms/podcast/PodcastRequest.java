package org.mediaportal.cms.podcast;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.mediaportal.cms.web.NoNullCharacter;
import org.mediaportal.cms.web.HttpUrl;

import java.util.List;

public record PodcastRequest(
        @NotBlank @NoNullCharacter @Size(max = 255) String title,
        @NotNull List<@NotNull @Valid Episode> episodes) {

    public record Episode(
            @NotNull @Positive Integer number,
            @NotBlank @NoNullCharacter @Size(max = 255) String title,
            @NotBlank @Size(max = 2048) @HttpUrl String audioUrl,
            @NotNull @Positive Integer durationSeconds) {
    }
}
