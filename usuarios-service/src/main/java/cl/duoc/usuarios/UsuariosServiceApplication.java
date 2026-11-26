package cl.duoc.usuarios;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "API Gas El Volcán",
				version = "1.0",
				description = """
            API REST que centraliza y facilita la comunicación con los 
            distintos microservicios de Gas El Volcán. Proporciona acceso 
            unificado a las funcionalidades de gestión de productos, usuarios 
            y ventas, permitiendo administrar la información y las operaciones 
            de la empresa de manera organizada, segura y eficiente.

            Esta API utiliza una arquitectura de microservicios y un API Gateway 
            como punto de entrada centralizado para las solicitudes.
            """
		),

		servers = {
				@Server(
						url = "/",
						description = "API Gateway - Gas El Volcán"
				)
		}
)
@SecurityScheme(
		name = "BearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Pega aquí el token JWT obtenido en /api/v1/usuarios/login (sin la palabra 'Token')"
)
public class UsuariosServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UsuariosServiceApplication.class, args);
	}
}