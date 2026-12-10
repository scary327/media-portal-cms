package org.mediaportal.cms.article;

import org.mediaportal.cms.web.ApiException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository repository;

    public ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    public List<ArticleResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(ArticleResponse::from).toList();
    }

    public ArticleResponse findById(long id) {
        return ArticleResponse.from(getArticle(id));
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = new Article(request.title(), request.text(), request.author(), publicationDate(request));
        return ArticleResponse.from(repository.save(article));
    }

    @Transactional
    public ArticleResponse update(long id, ArticleRequest request) {
        Article article = getArticle(id);
        article.update(request.title(), request.text(), request.author(), publicationDate(request));
        return ArticleResponse.from(article);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(getArticle(id));
    }

    private static LocalDate publicationDate(ArticleRequest request) {
        try {
            LocalDate date = LocalDate.parse(request.publicationDate());
            if (date.getYear() > 0) {
                return date;
            }
        } catch (DateTimeParseException exception) {
            throw ApiException.invalidField("publicationDate", "Укажите существующую дату в формате YYYY-MM-DD");
        }
        throw ApiException.invalidField("publicationDate", "Год публикации должен быть положительным");
    }

    private Article getArticle(long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Статья с идентификатором " + id + " отсутствует"));
    }
}
