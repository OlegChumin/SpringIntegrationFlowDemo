package org.example.springintegrationflowdemo.demobasic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Базовая OpenAPI-конфигурация для demo-basic-flow.
 */
@Configuration
public class BasicFlowOpenApiConfiguration {

    /**
     * Описывает учебное API базового flow.
     *
     * @return OpenAPI metadata
     */
    @Bean
    public OpenAPI basicFlowOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Demo Basic Flow API")
                        .version("1.0")
                        .description("Учебное API для базового Spring Integration flow с gateway, transformer, filter, router и errorChannel."));
    }
}
