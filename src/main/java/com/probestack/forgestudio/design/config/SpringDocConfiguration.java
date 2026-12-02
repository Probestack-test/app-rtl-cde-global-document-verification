package com.probestack.forgestudio.design.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SpringDocConfiguration {

    @Bean(name = "com.probestack.forgestudio.design.config.SpringDocConfiguration.apiInfo")
    OpenAPI apiInfo() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("Global Document Verification")
                                .description("# Introduction This API can be used for document verification  ")
                                .contact(
                                        new Contact()
                                                .name("Equifax Developer Center Support")
                                                .url("https://developer.equifax.com/contact")
                                )
                                .version("v3.1")
                )
                .components(
                        new Components()
                                .addSecuritySchemes("OAuth_2.0", new SecurityScheme()
                                .type(SecurityScheme.Type.OAUTH2)
                                .flows(new OAuthFlows().clientCredentials(
                                        new OAuthFlow()
                                                .tokenUrl("/oauth2/token")
                                                .scopes(new Scopes()
                                                        .addString("api.read", "Read results and images of verifications")
                                                        .addString("api.write", "Start verifications and send images"))))
                        )
                )
        ;
    }
}
