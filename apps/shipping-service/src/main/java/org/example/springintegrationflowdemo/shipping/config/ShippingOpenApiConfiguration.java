package org.example.springintegrationflowdemo.shipping.config;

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
import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI-описание для shipping-service.
 */
@Configuration
public class ShippingOpenApiConfiguration {

    /**
     * Описывает контракт shipping-service.
     *
     * @return OpenAPI metadata и endpoint definitions
     */
    @Bean
    public OpenAPI shippingOpenApi() {
        Components components = new Components();
        registerSchema(components, ShipmentRequest.class);
        registerSchema(components, ShipmentResponse.class);

        return new OpenAPI()
                .info(new Info()
                        .title("Shipping Service API")
                        .version("1.0")
                        .description("API создания shipment для order processing demo."))
                .components(components)
                .paths(new Paths().addPathItem("/api/shipments", new PathItem().post(
                        new Operation()
                                .addTagsItem("Shipping Service")
                                .summary("Создать shipment")
                                .description("Принимает shipment request и возвращает статус попытки создания отправления.")
                                .requestBody(new RequestBody()
                                        .required(true)
                                        .content(new io.swagger.v3.oas.models.media.Content()
                                                .addMediaType("application/json",
                                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(ShipmentRequest.class)))))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse()
                                        .description("Результат обработки shipment request")
                                        .content(new io.swagger.v3.oas.models.media.Content()
                                                .addMediaType("application/json",
                                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(ShipmentResponse.class)))))))));
    }

    private void registerSchema(Components components, Class<?> type) {
        ModelConverters.getInstance().readAll(type).forEach(components::addSchemas);
    }

    private Schema<?> schemaRef(Class<?> type) {
        return new Schema<>().$ref("#/components/schemas/" + type.getSimpleName());
    }
}
