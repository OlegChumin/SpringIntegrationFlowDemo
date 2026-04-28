package org.example.springintegrationflowdemo.orchestrator.config;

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
import org.example.springintegrationflowdemo.contracts.CreateOrderRequest;
import org.example.springintegrationflowdemo.contracts.OrderResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI-описание для order-orchestrator.
 */
@Configuration
public class OrderOrchestratorOpenApiConfiguration {

    /**
     * Описывает API order-orchestrator.
     *
     * @return OpenAPI metadata и endpoint definitions
     */
    @Bean
    public OpenAPI orderOrchestratorOpenApi() {
        Components components = new Components();
        registerSchema(components, CreateOrderRequest.class);
        registerSchema(components, OrderResponse.class);

        return new OpenAPI()
                .info(new Info()
                        .title("Order Orchestrator API")
                        .version("1.0")
                        .description("API оркестрации заказов с reserve, charge, shipment и compensation flow."))
                .components(components)
                .paths(new Paths().addPathItem("/orders", new PathItem().post(
                        new Operation()
                                .addTagsItem("Order Orchestrator")
                                .summary("Создать заказ и запустить полный integration flow")
                                .description("Принимает заказ, split-ит его по позициям, резервирует товар, обрабатывает оплату, доставку, компенсацию и публикацию notification events.")
                                .requestBody(new RequestBody()
                                        .required(true)
                                        .content(new io.swagger.v3.oas.models.media.Content()
                                                .addMediaType("application/json",
                                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(CreateOrderRequest.class)))))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse()
                                        .description("Финальный ответ orchestration flow")
                                        .content(new io.swagger.v3.oas.models.media.Content()
                                                .addMediaType("application/json",
                                                        new io.swagger.v3.oas.models.media.MediaType().schema(schemaRef(OrderResponse.class)))))))));
    }

    private void registerSchema(Components components, Class<?> type) {
        ModelConverters.getInstance().readAll(type).forEach(components::addSchemas);
    }

    private Schema<?> schemaRef(Class<?> type) {
        return new Schema<>().$ref("#/components/schemas/" + type.getSimpleName());
    }
}
