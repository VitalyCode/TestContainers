package TestContainersPackeg;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

// Аннотируем весь класс для включения поддержки TestContainers
@Testcontainers

@RestClientTest
public class ApplicationIntegrationTests {

	// Используем аннотацию @Container для объявления наших контейнеров
	@Container
	public static GenericContainer<?> devApp = new GenericContainer<>("devapp");

	@Container
	public static GenericContainer<?> prodApp = new GenericContainer<>("prodapp");

	@Autowired
	WebTestClient webTestClient;

	// Перед всеми тестами ничего специально запускать не нужно,
	// TestContainers сделает это автоматически.
	//@BeforeAll // Не нужен, так как TestContainers сам всё запустит
	//public static void setup() {}

	@Test
	public void testHealthEndpointInDevMode() {
		// Выполняем GET-запрос к endpoint '/health' для дев-разработки
		webTestClient.get()
				.uri(devApp.getHost() + ":" + devApp.getFirstMappedPort() + "/health")
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus().isEqualTo(HttpStatus.OK)
				.expectBody(String.class)
				.value(body -> body.contains("\"profile\": \"dev\"")); // Проверяем наличие строки "dev"
	}

	@Test
	public void testHealthEndpointInProdMode() {
		// Аналогичный тест для продакшн-конфигурации
		webTestClient.get()
				.uri(prodApp.getHost() + ":" + prodApp.getFirstMappedPort() + "/health")
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus().isEqualTo(HttpStatus.OK)
				.expectBody(String.class)
				.value(body -> body.contains("\"profile\": \"prod\"")); // Проверяем наличие строки "prod"
	}

}

