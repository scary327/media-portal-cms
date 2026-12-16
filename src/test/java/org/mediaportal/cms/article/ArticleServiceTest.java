package org.mediaportal.cms.article;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mediaportal.cms.web.ApiException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository repository;

    @InjectMocks
    private ArticleService service;

    @Test
    void updatesExistingArticle() {
        Article article = new Article("Черновик", "Текст", "Анна", LocalDate.of(2025, 1, 1));
        ReflectionTestUtils.setField(article, "id", 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(article));

        ArticleResponse response = service.update(1L,
                new ArticleRequest("Заголовок", "Новый текст", "Елена", "2025-02-01"));

        assertThat(response).isEqualTo(new ArticleResponse(1L, "Заголовок", "Новый текст", "Елена",
                LocalDate.of(2025, 2, 1)));
        assertThat(article.getText()).isEqualTo("Новый текст");
    }

    @Test
    void rejectsImpossibleDateBeforeSaving() {
        ArticleRequest request = new ArticleRequest("Заголовок", "Текст", "Анна", "2025-02-30");

        ApiException error = assertThrows(ApiException.class, () -> service.create(request));

        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(repository);
    }

    @Test
    void reportsMissingArticle() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ApiException error = assertThrows(ApiException.class, () -> service.findById(1L));

        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
