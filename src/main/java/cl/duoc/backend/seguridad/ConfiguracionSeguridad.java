package cl.duoc.backend.seguridad;

import cl.duoc.backend.dto.ErrorSalidaDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class ConfiguracionSeguridad {

	private final FiltroAutenticacionJwt filtroAutenticacionJwt;
	private final DetallesUsuarioServicio detallesUsuarioServicio;
	private final ObjectMapper objectMapper;
	private final String origenesCors;

	public ConfiguracionSeguridad(
			FiltroAutenticacionJwt filtroAutenticacionJwt,
			DetallesUsuarioServicio detallesUsuarioServicio,
			ObjectMapper objectMapper,
			@Value("${cors.origenes}") String origenesCors) {
		this.filtroAutenticacionJwt = filtroAutenticacionJwt;
		this.detallesUsuarioServicio = detallesUsuarioServicio;
		this.objectMapper = objectMapper;
		this.origenesCors = origenesCors;
	}

	@Bean
	public PasswordEncoder codificadorClaves() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	public AuthenticationManager administradorAutenticacion(PasswordEncoder codificadorClaves) {
		DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
		proveedor.setUserDetailsService(detallesUsuarioServicio);
		proveedor.setPasswordEncoder(codificadorClaves);
		return new ProviderManager(proveedor);
	}

	@Bean
	public CorsConfigurationSource configuracionCors() {
		CorsConfiguration configuracion = new CorsConfiguration();
		configuracion.setAllowedOrigins(Arrays.stream(origenesCors.split(","))
				.map(String::trim)
				.filter(origen -> !origen.isEmpty())
				.toList());
		configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		configuracion.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource origen = new UrlBasedCorsConfigurationSource();
		origen.registerCorsConfiguration("/**", configuracion);
		return origen;
	}

	@Bean
	public SecurityFilterChain cadenaFiltrosSeguridad(HttpSecurity http) throws Exception {
		http
				.cors(cors -> cors.configurationSource(configuracionCors()))
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(excepciones -> excepciones
						.authenticationEntryPoint((solicitud, respuesta, excepcion) ->
								escribirError(respuesta, HttpServletResponse.SC_UNAUTHORIZED, "No estás autenticado"))
						.accessDeniedHandler((solicitud, respuesta, excepcion) ->
								escribirError(respuesta, HttpServletResponse.SC_FORBIDDEN,
										"No tienes permiso para acceder a este recurso")))
				.authorizeHttpRequests(autorizacion -> autorizacion
						.requestMatchers(
								"/error",
								"/v3/api-docs",
								"/v3/api-docs/**",
								"/swagger-ui/**",
								"/swagger-ui.html",
								"/swagger-resources/**",
								"/webjars/**").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/v1/productos/**").permitAll()
						.anyRequest().authenticated())
				.addFilterBefore(filtroAutenticacionJwt, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	private void escribirError(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
		respuesta.setStatus(estado);
		respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
		respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(respuesta.getWriter(), new ErrorSalidaDTO(mensaje, List.of()));
	}
}
