package com.iaiaia.backend.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.iaiaia.backend.status.response.StatusResponse;

/** Sobe o servidor em uma porta livre e chama a rota por HTTP, com o PostgreSQL de verdade. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class StatusE2ETest {

	@LocalServerPort
	private int port;

	@Autowired
	private JdbcClient jdbcClient;

	private RestTestClient client;

	@BeforeEach
	void setUp() {
		client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
	}

	@Test
	void getReturnsTheRealDatabaseStatus() {
		var response = client.get()
			.uri("/v1/status")
			.exchange()
			.expectStatus().isOk()
			.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
			.expectBody(StatusResponse.class)
			.returnResult()
			.getResponseBody();

		// Compara com o que o próprio banco informa, sem passar pela API.
		var version = jdbcClient.sql("show server_version").query(String.class).single();
		var maxConnections = jdbcClient.sql("show max_connections").query(String.class).single();

		assertThat(response).isNotNull();
		assertThat(response.updatedAt()).isBetween(Instant.now().minus(Duration.ofMinutes(1)), Instant.now());
		assertThat(version).startsWith(response.database().version());
		assertThat(response.database().version()).isNotBlank();
		assertThat(response.database().maxConnections()).isEqualTo(Integer.parseInt(maxConnections));
		assertThat(response.database().openedConnections()).isPositive();
	}

	@Test
	void postIsNotAllowed() {
		client.post()
			.uri("/v1/status")
			.exchange()
			.expectStatus().isEqualTo(405)
			.expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
			.expectBody()
			.jsonPath("$.detail").isEqualTo("Método POST não permitido nesta rota.");
	}

}
