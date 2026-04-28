package org.example.springintegrationflowdemo.payment.config;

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
import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI-описание для payment-service.
 */
@Configuration
public class PaymentOpenApiConfiguration {

    /**
     * Описывает контракт payment-service.
     *
     * @return OpenAPI metadata и endpoint definitions
     */
    @Bean
    public OpenAPI paymentOpenApi() {
        Components components = new Components();
        registerSchema(components, PaymentChargeRequest.class);
        registerSchema(components, PaymentChargeResponse.class);
        registerSchema(components, PaymentRefundRequest.class);
        registerSchema(components, PaymentRefundResponse.class);

        return new OpenAPI()
                .info(new Info()
                        .title("Payment Service API")
                        .version("1.0")
                        .description("API charge/refund операций для order processing demo."))
                .components(components)
                .paths(new Paths()
                        .addPathItem("/api/payments/charges", new PathItem().post(
                                operation(
                                        "Payment Service",
                                        "Списать средства",
                                        "Принимает charge-запрос и возвращает статус попытки списания.",
                                        PaymentChargeRequest.class,
                                        PaymentChargeResponse.class)))
                        .addPathItem("/api/payments/refunds", new PathItem().post(
                                operation(
                                        "Payment Service",
                                        "Вернуть средства",
                                        "Запускает компенсационную refund-операцию для ранее успешной транзакции.",
                                        PaymentRefundRequest.class,
                                        PaymentRefundResponse.class))));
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
