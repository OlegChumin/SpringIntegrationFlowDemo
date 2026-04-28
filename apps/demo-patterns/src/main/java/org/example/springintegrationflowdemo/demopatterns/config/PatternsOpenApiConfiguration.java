package org.example.springintegrationflowdemo.demopatterns.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.example.springintegrationflowdemo.demopatterns.api.QuoteRequest;
import org.example.springintegrationflowdemo.demopatterns.api.QuoteResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Явно описывает OpenAPI-спецификацию для endpoint-ов, которые принимаются
 * через Spring Integration HTTP inbound gateway.
 */
@Configuration
public class PatternsOpenApiConfiguration {

    /**
     * Описывает API модуля с message-based patterns.
     *
     * @return OpenAPI metadata и endpoint definitions
     */
    @Bean
    public OpenAPI patternsOpenApi() {
        Components components = new Components();
        registerSchema(components, QuoteRequest.class);
        registerSchema(components, QuoteResponse.class);

        return new OpenAPI()
                .info(new Info()
                        .title("Demo Patterns API")
                        .version("1.0")
                        .description("Учебное API для splitter, aggregator, publish-subscribe, enrichment и wireTap."))
                .components(components)
                .paths(new Paths().addPathItem("/demo/patterns/quotes", new PathItem().post(
                        new Operation()
                                .addTagsItem("Demo Patterns")
                                .summary("Рассчитать quote через split/aggregate flow")
                                .description("Запускает HTTP inbound gateway, enrich-ит headers, split-ит список товаров, обогащает каждую позицию каталогом и агрегирует ответ обратно.")
                                .requestBody(new RequestBody()
                                        .required(true)
                                        .description("Входной запрос на расчет коммерческого предложения")
                                        .content(new io.swagger.v3.oas.models.media.Content()
                                                .addMediaType("application/json", new io.swagger.v3.oas.models.media.MediaType()
                                                        .schema(schemaRef(QuoteRequest.class)))))
                                .responses(new ApiResponses().addApiResponse("200",
                                        new ApiResponse()
                                                .description("Итоговый результат обработки flow")
                                                .content(new io.swagger.v3.oas.models.media.Content()
                                                        .addMediaType("application/json", new io.swagger.v3.oas.models.media.MediaType()
                                                                .schema(schemaRef(QuoteResponse.class)))))))));
    }

    private void registerSchema(Components components, Class<?> type) {
        ModelConverters.getInstance().readAll(type).forEach(components::addSchemas);
    }

    private Schema<?> schemaRef(Class<?> type) {
        return new Schema<>().$ref("#/components/schemas/" + type.getSimpleName());
    }
}
