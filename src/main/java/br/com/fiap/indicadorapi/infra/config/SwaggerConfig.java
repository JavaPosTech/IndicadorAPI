package br.com.fiap.indicadorapi.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IndicadorAPI")
                        .version("1.0.0")
                        .description("Microsserviço do Zelo que acompanha os eventos das jornadas e calcula os indicadores de cumprimento dos prazos legais e os gargalos da rede, sem guardar dados pessoais."));
    }
}