package org.mediaportal.cms.article;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.mediaportal.cms.web.NoNullCharacter;

public record ArticleRequest(
        @NotBlank @NoNullCharacter @Size(max = 255) String title,
        @NotBlank @NoNullCharacter String text,
        @NotBlank @NoNullCharacter @Size(max = 255) String author,
        @NotBlank @Pattern(regexp = "[0-9]{4}-[0-9]{2}-[0-9]{2}", message = "Укажите дату в формате YYYY-MM-DD")
        @Schema(type = "string", format = "date", example = "2025-02-01")
        String publicationDate) {
}
