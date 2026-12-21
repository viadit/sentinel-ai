package com.sentinelai.telemetry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class TelemetryServiceApplicationTests {

	@LocalServerPort
	private int port;

	private final HttpClient client = HttpClient.newHttpClient();
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void contextLoads() {
	}

	@Test
	void healthEndpointShouldReturnUp() throws Exception {

		HttpResponse<String> response = sendGetRequest(
				"/actuator/health"
		);

		assertEquals(200, response.statusCode());
		var json = objectMapper.readTree(response.body());
		assertEquals("UP", json.path("status").asString());
		//assertTrue(response.body().contains("\"status\":\"UP\""));
	}

	@Test
	void envEndpointShouldNotBeExposed() throws Exception {

		HttpResponse<String> response = sendGetRequest(
				"/actuator/env"
		);

		assertEquals(404, response.statusCode());
	}

	private HttpResponse<String> sendGetRequest(String endpoint)
			throws Exception {

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("http://127.0.0.1:" + port + endpoint))
				.GET()
				.build();

		return client.send(
				request,
				HttpResponse.BodyHandlers.ofString()
		);
	}

}
