package com.mak.CurePointBackend;

import com.mak.CurePointBackend.services.auth.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@RequiredArgsConstructor
public class CurePointBackendApplication {

	private final ApiKeyService apiKeyService;

	public static void main(String[] args) {
		SpringApplication.run(CurePointBackendApplication.class, args);
	}

	@Bean
	public CommandLineRunner generateTestApiKey() {
		return args -> {

			String apiKey = apiKeyService.generateApiKey("1", "Test Mobile App", 365);
			System.out.println("=========================================");
			System.out.println("TEST API KEY GENERATED:");
			System.out.println("API Key: " + apiKey);
			System.out.println("Header: X-API-Key: " + apiKey);
			System.out.println("User ID: 1");
			System.out.println("Expires: 365 days");
			System.out.println("=========================================");
		};
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
						.allowedOriginPatterns("*")
						.allowedMethods("*")
						.allowedHeaders("*")
						.allowCredentials(false)
						.maxAge(3600);
			}
		};
	}

}
