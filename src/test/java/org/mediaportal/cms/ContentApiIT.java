package org.mediaportal.cms;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=${TEST_DB_URL:jdbc:tc:postgresql:17:///media_portal_test}",
        "spring.datasource.username=${TEST_DB_USER:media_portal}",
        "spring.datasource.password=${TEST_DB_PASSWORD:media_portal}"
})
class ContentApiIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private JdbcTemplate jdbc;

    @ParameterizedTest(name = "{0}")
    @MethodSource("resources")
    void supportsCrud(String path, String input) throws Exception {
        long id = create(path, input);
        String item = path + "/" + id;
        String updated = input.replace("Материал", "Вторая редакция");

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
        mvc.perform(get(item))
                .andExpect(status().isOk())
                .andExpect(content().json(input));
        mvc.perform(put(item).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(content().json(updated));
        mvc.perform(get(item))
                .andExpect(status().isOk())
                .andExpect(content().json(updated));
        mvc.perform(delete(item))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get(item))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.instance").value(item));
        mvc.perform(put(item).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isNotFound());
        mvc.perform(delete(item))
                .andExpect(status().isNotFound());
    }

    @Test
    void replacesPodcastEpisodesAndDeletesOrphansInPostgres() throws Exception {
        long id = create("/api/podcasts", """
                {"title":"Подкаст","episodes":[
                  {"number":2,"title":"Второй","audioUrl":"https://example.com/2.mp3","durationSeconds":60},
                  {"number":1,"title":"Первый","audioUrl":"https://example.com/1.mp3","durationSeconds":45}
                ]}
                """);
        String path = "/api/podcasts/" + id;
        mvc.perform(get(path))
                .andExpect(jsonPath("$.episodes[0].number").value(1));
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Новый сезон","episodes":[
                  {"number":3,"title":"Третий","audioUrl":"https://example.com/3.mp3","durationSeconds":75},
                  {"number":2,"title":"Второй выпуск","audioUrl":"https://example.com/2.mp3","durationSeconds":90}
                ]}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes[0].number").value(2))
                .andExpect(jsonPath("$.episodes[0].title").value("Второй выпуск"))
                .andExpect(jsonPath("$.episodes[0].durationSeconds").value(90));
        assertThat(jdbc.queryForList(
                "SELECT episode_number FROM podcast_episodes WHERE podcast_id = ? ORDER BY episode_number",
                Integer.class, id)).containsExactly(2, 3);

        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Ошибочный запрос","episodes":[
                  {"number":2,"title":"Второй","audioUrl":"https://example.com/2.mp3","durationSeconds":0}
                ]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("episodes[0].durationSeconds"));
        mvc.perform(get(path))
                .andExpect(jsonPath("$.title").value("Новый сезон"))
                .andExpect(jsonPath("$.episodes.length()").value(2));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM podcast_episodes WHERE podcast_id = ?", Long.class, id))
                .isZero();
    }

    @Test
    void returnsFieldErrorsForInvalidInput() throws Exception {
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","url":"https://:443/video","durationSeconds":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("title", "url", "durationSeconds")));
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Подкаст","episodes":[
                  {"number":1,"title":"Первый","audioUrl":"https://example.com/1.mp3","durationSeconds":60},
                  {"number":1,"title":"Ещё один","audioUrl":"https://example.com/2.mp3","durationSeconds":120}
                ]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("episodes[1].number"));
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Материал","text":"Текст\\u0000","author":"Анна","publicationDate":"2025-01-01"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("text"));
        mvc.perform(get("/api/videos/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    void rejectsMalformedJsonAndWrongScalarTypes() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Материал","text":"Текст","author":"Анна","publicationDate":[2025,1,1]}
                """))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Видео","url":"https://example.com/video.mp4","durationSeconds":5.5}
                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exposesSwaggerUiAndOpenApi() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths[*].get.tags[0]", hasItems("Статьи", "Видео", "Подкасты")))
                .andExpect(jsonPath("$.paths['/api/podcasts/{id}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/podcasts/{id}'].put.responses['400']['$ref']")
                        .value("#/components/responses/BadRequest"));
    }

    private long create(String path, String input) throws Exception {
        var response = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(input))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(content().json(input))
                .andReturn().getResponse();
        long id = mapper.readTree(response.getContentAsByteArray()).get("id").asLong();
        assertThat(response.getHeader("Location")).isEqualTo(path + "/" + id);
        return id;
    }

    private static Stream<Arguments> resources() {
        return Stream.of(
                Arguments.of("/api/articles", """
                        {"title":"Материал","text":"Текст статьи","author":"Анна","publicationDate":"2025-02-01"}
                        """),
                Arguments.of("/api/videos", """
                        {"title":"Материал","url":"https://example.com/video.mp4","durationSeconds":90}
                        """),
                Arguments.of("/api/podcasts", """
                        {"title":"Материал","episodes":[]}
                        """));
    }
}
