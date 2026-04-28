package org.example.springintegrationflowdemo.inventory.config;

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
import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI-описание для inventory-service.
 */
@Configuration
public class InventoryOpenApiConfiguration {

    /**
     * Описывает контракт inventory-service.
     *
     * @return OpenAPI metadata и endpoint definitions
     */
    @Bean
    public OpenAPI inventoryOpenApi() {
        Components components = new Components();
        registerSchema(components, InventoryReservationRequest.class);
        registerSchema(components, InventoryReservationResponse.class);
        registerSchema(components, InventoryReleaseRequest.class);
        registerSchema(components, InventoryReleaseResponse.class);

        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Service API")
                        .version("1.0")
                        .description("API резервирования и release-компенсации для order processing demo."))
                .components(components)
                .paths(new Paths()
                        .addPathItem("/api/inventory/reservations", new PathItem().post(
                                operation(
                                        "Inventory Service",
                                        "Зарезервировать товарную позицию",
                                        "Обрабатывает reserve-запрос через Spring Integration HTTP inbound flow.",
                                        InventoryReservationRequest.class,
                                        InventoryReservationResponse.class)))
                        .addPathItem("/api/inventory/releases", new PathItem().post(
                                operation(
                                        "Inventory Service",
                                        "Освободить ранее сделанные резервы",
                                        "Используется как компенсационная операция после неуспешной оплаты или доставки.",
                                        InventoryReleaseRequest.class,
                                        InventoryReleaseResponse.class))));
    }

    private Operation operation(String tag, String summary, String description, Class<?> requestType, Class<?> responseType) {
        return new Operation()
                .addTagsItem(tag)
                .summary(summary)
                .description(description)
                .requestBody(new RequestBody()
                        .required(true)
                        .content(new io.swagger.v3.oas.models.media.Content()
                                .addMediaType("application/json",
                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(requestType)))))
                .responses(new ApiResponses().addApiResponse("200", new ApiResponse()
                        .description("Операция выполнена")
                        .content(new io.swagger.v3.oas.models.media.Content()
                                .addMediaType("application/json",
                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(responseType))))));
    }

    private void registerSchema(Components components, Class<?> type) {
        ModelConverters.getInstance().readAll(type).forEach(components::addSchemas);
    }

    private Schema<?> schemaRef(Class<?> type) {
        return new Schema<>().$ref("#/components/schemas/" + type.getSimpleName());
    }
}
