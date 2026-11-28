package cl.duoc.backend.seguridad;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionSwagger {

	private static final String ESQUEMA_SEGURIDAD = "Bearer JWT";

	@Bean
	public OpenAPI documentacionApi() {
		return new OpenAPI()
				.info(new Info().title("API Ferretería Los Maestros")
						.description("Documentación de la API de Ferretería Los Maestros")
						.version("v1"))
				.addSecurityItem(new SecurityRequirement().addList(ESQUEMA_SEGURIDAD))
				.components(new Components().addSecuritySchemes(ESQUEMA_SEGURIDAD, new SecurityScheme()
						.type(SecurityScheme.Type.HTTP)
						.scheme("bearer")
						.bearerFormat("JWT")));
	}
}
