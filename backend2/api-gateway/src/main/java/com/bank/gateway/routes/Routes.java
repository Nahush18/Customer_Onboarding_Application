package com.bank.gateway.routes;

import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class Routes {

	@Bean
	public RouterFunction<ServerResponse> customerServiceRoutes() {
	    return GatewayRouterFunctions.route("customer-service")
	            .route(RequestPredicates.path("/api/customers/**"), HandlerFunctions.http("http://localhost:8081"))
	            .route(RequestPredicates.path("/api/auth/**"), HandlerFunctions.http("http://localhost:8081"))
	            .route(RequestPredicates.path("/api/admin/**"), HandlerFunctions.http("http://localhost:8081"))
	            .route(RequestPredicates.path("/customer-service/v3/api-docs"), HandlerFunctions.http("http://localhost:8081/v3/api-docs"))
	            .route(RequestPredicates.path("/customer-service/v3/api-docs/swagger-config"), HandlerFunctions.http("http://localhost:8081/v3/api-docs/swagger-config"))
	            .build();
	}

	@Bean
	public RouterFunction<ServerResponse> accountServiceRoutes() {
	    return GatewayRouterFunctions.route("account-service")
	            .route(RequestPredicates.path("/api/accounts/**"), HandlerFunctions.http("http://localhost:8083"))
	            .route(RequestPredicates.path("/account-service/v3/api-docs"), HandlerFunctions.http("http://localhost:8083/v3/api-docs"))
	            .route(RequestPredicates.path("/account-service/v3/api-docs/swagger-config"), HandlerFunctions.http("http://localhost:8083/v3/api-docs/swagger-config"))
	            .build();
	}

	@Bean
	public RouterFunction<ServerResponse> kycServiceRoutes() {
	    return GatewayRouterFunctions.route("kyc-service")
	            .route(RequestPredicates.path("/api/kyc/**"), HandlerFunctions.http("http://localhost:8082"))
	            .route(RequestPredicates.path("/kyc-service/v3/api-docs"), HandlerFunctions.http("http://localhost:8082/v3/api-docs"))
	            .route(RequestPredicates.path("/kyc-service/v3/api-docs/swagger-config"), HandlerFunctions.http("http://localhost:8082/v3/api-docs/swagger-config"))
	            .build();
	}


}
