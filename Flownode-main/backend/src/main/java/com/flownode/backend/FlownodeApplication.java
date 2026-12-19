package com.flownode.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(excludeName = {"org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration"})
public class FlownodeApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlownodeApplication.class, args);
	}

	@org.springframework.context.annotation.Bean
	public org.springframework.web.client.RestClient.Builder restClientBuilder() {
		return org.springframework.web.client.RestClient.builder();
	}
}
-----