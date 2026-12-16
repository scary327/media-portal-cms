package org.mediaportal.cms.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.mediaportal.cms.web.NoNullCharacter;
import org.mediaportal.cms.web.HttpUrl;

public record VideoRequest(
        @NotBlank @NoNullCharacter @Size(max = 255) String title,
        @NotBlank @Size(max = 2048) @HttpUrl String url,
        @NotNull @Positive Integer durationSeconds) {
}
