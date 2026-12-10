package org.mediaportal.cms.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "body", nullable = false, columnDefinition = "text")
    private String text;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private LocalDate publicationDate;

    protected Article() {
    }

    Article(String title, String text, String author, LocalDate publicationDate) {
        update(title, text, author, publicationDate);
    }

    void update(String title, String text, String author, LocalDate publicationDate) {
        this.title = title;
        this.text = text;
        this.author = author;
        this.publicationDate = publicationDate;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getText() {
        return text;
    }

    String getAuthor() {
        return author;
    }

    LocalDate getPublicationDate() {
        return publicationDate;
    }
}
