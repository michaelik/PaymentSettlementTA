package com.example.payment_settlement_service.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {

    @Bean
    fun paymentsOpenAPI(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("Payment Initiation & Settlement API")
                    .description(
                        "Onboard merchants, process payments, and settle in batches. " +
                            "All endpoints require HTTP Basic auth.",
                    )
                    .version("1.0"),
            )
            .addSecurityItem(SecurityRequirement().addList(BASIC_AUTH))
            .components(
                Components().addSecuritySchemes(
                    BASIC_AUTH,
                    SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("basic"),
                ),
            )

    companion object {
        private const val BASIC_AUTH = "basicAuth"
    }
}
