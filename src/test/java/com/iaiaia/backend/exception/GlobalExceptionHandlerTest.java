package com.iaiaia.backend.exception;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.SQLException;

import org.hibernate.TransactionException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.iaiaia.backend.status.controller.StatusController;
import com.iaiaia.backend.status.service.StatusService;

@WebMvcTest(StatusController.class)
class GlobalExceptionHandlerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StatusService statusService;

	@Test
	void apiExceptionUsesItsOwnStatusAndMessage() throws Exception {
		given(statusService.getStatus()).willThrow(new ApiException(HttpStatus.CONFLICT, "Regra violada."));
		expectProblem(get("/v1/status"), 409, "Regra violada.");
	}

	@Test
	void databaseFailureReturns503WithoutInternals() throws Exception {
		given(statusService.getStatus()).willThrow(new DataAccessResourceFailureException("segredo"));
		expectProblem(get("/v1/status"), 503, "Banco de dados indisponível. Tente novamente em instantes.");
	}

	@Test
	void connectionLostDuringTransactionReturns503() throws Exception {
		given(statusService.getStatus()).willThrow(new JpaSystemException(
				new TransactionException("segredo", new SQLException("Connection is closed"))));
		expectProblem(get("/v1/status"), 503, "Banco de dados indisponível. Tente novamente em instantes.");
	}

	@Test
	void databaseShutdownReturns503() throws Exception {
		given(statusService.getStatus()).willThrow(new JpaSystemException(
				new RuntimeException("segredo", new SQLException("segredo", "57P01"))));
		expectProblem(get("/v1/status"), 503, "Banco de dados indisponível. Tente novamente em instantes.");
	}

	@Test
	void otherJpaErrorReturns500() throws Exception {
		given(statusService.getStatus()).willThrow(new JpaSystemException(
				new TransactionException("segredo", new SQLException("segredo", "23505"))));
		expectProblem(get("/v1/status"), 500, "Ocorreu um erro interno.");
	}

	@Test
	void unexpectedErrorReturns500WithoutInternals() throws Exception {
		given(statusService.getStatus()).willThrow(new IllegalStateException("segredo"));
		expectProblem(get("/v1/status"), 500, "Ocorreu um erro interno.");
	}

	@Test
	void unknownRouteReturns404() throws Exception {
		expectProblem(get("/v1/nao-existe"), 404, "Rota não encontrada.");
	}

	@Test
	void wrongMethodReturns405() throws Exception {
		expectProblem(post("/v1/status"), 405, "Método POST não permitido nesta rota.");
	}

	private void expectProblem(RequestBuilder request, int status, String detail) throws Exception {
		mockMvc.perform(request)
			.andExpect(status().is(status))
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(status))
			.andExpect(jsonPath("$.detail").value(detail));
	}

}
