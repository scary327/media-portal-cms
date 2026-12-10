package org.mediaportal.cms.web;

import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ApiDocumentation {

    @Bean
    OpenApiCustomizer contentErrors() {
        return api -> {
            api.getComponents().addSchemas("ApiProblem", new ObjectSchema()
                    .addProperty("type", new StringSchema())
                    .addProperty("title", new StringSchema())
                    .addProperty("status", new IntegerSchema())
                    .addProperty("detail", new StringSchema())
                    .addProperty("instance", new StringSchema())
                    .addProperty("errors", new ArraySchema().items(new ObjectSchema()
                            .addProperty("field", new StringSchema())
                            .addProperty("message", new StringSchema()))));
            api.getComponents().addResponses("BadRequest", problemResponse("Некорректный запрос"));
            api.getComponents().addResponses("NotFound", problemResponse("Ресурс отсутствует"));

            api.getPaths().forEach((path, item) -> {
                if (path.endsWith("/{id}")) {
                    item.readOperations().forEach(operation -> {
                        operation.getResponses().addApiResponse("400", new ApiResponse().$ref("BadRequest"));
                        operation.getResponses().addApiResponse("404", new ApiResponse().$ref("NotFound"));
                    });
                } else if (item.getPost() != null) {
                    item.getPost().getResponses().addApiResponse("400", new ApiResponse().$ref("BadRequest"));
                }
            });
        };
    }

    private static ApiResponse problemResponse(String description) {
        return new ApiResponse().description(description)
                .content(new Content().addMediaType("application/problem+json",
                        new MediaType().schema(new ObjectSchema().$ref("#/components/schemas/ApiProblem"))));
    }
}
