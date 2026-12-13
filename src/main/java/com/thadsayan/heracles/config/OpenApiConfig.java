package com.thadsayan.heracles.config;

import com.thadsayan.heracles.common.response.ApiErrorResponse;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        ResolvedSchema resolved = ModelConverters.getInstance()
                .resolveAsResolvedSchema(new AnnotatedType(ApiErrorResponse.class));

        Components components = new Components()
                .addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT"));
        components.addSchemas("ApiErrorResponse", resolved.schema);
        resolved.referencedSchemas.forEach(components::addSchemas);

        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Heracles API")
                        .version("1.0.0")
                        .description("""
                                REST API for tracking workouts, exercises, sets, and progress.
                                """)
                        .contact(new Contact()
                                .name("Heracles project")
                                .url("https://github.com/thadsayan27/heracles"))
                )
                .components(components);

        openAPI.addExtension("x-tagGroups", List.of(
                Map.of("name", "Core API",
                        "tags", List.of("Authentication", "Exercises", "Workouts")),
                Map.of("name", "User Queries",
                        "tags", List.of("User Exercises", "User Workouts"))));
        return openAPI;
    }

    @Bean
    @SuppressWarnings({"rawtypes", "unchecked"})
    public OpenApiCustomizer responseFieldsRequired() {
        return openApi -> {
            Map<String, Schema> schemas = openApi.getComponents().getSchemas();

            schemas.forEach((name, schema) -> {
                boolean isResponse = !name.endsWith("Request");
                if (!isResponse) return;

                Map<String, Schema> properties = schema.getProperties();
                if (properties == null) return;

                List<String> required = new ArrayList<>();
                properties.forEach((prop, propSchema) -> {
                    if (!Boolean.TRUE.equals(propSchema.getNullable())) {
                        required.add(prop);
                    }
                });
                schema.setRequired(required);
            });
        };
    }

    @Bean
    public OperationCustomizer addStandardErrorResponses() {
        return (operation, handlerMethod) -> {
            ApiResponses responses = operation.getResponses();
            if (responses == null) {
                responses = new ApiResponses();
                operation.setResponses(responses);
            }

            addErrorResponse(responses, "400", "Bad request");
            addErrorResponse(responses, "401", "Authentication required or token invalid");
            addErrorResponse(responses, "404", "Resource not found");
            addErrorResponse(responses, "409", "Request conflicts with existing state");
            return operation;
        };
    }

    private void addErrorResponse(ApiResponses responses, String code, String description) {
        responses.addApiResponse(code, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiErrorResponse")))));
    }
}