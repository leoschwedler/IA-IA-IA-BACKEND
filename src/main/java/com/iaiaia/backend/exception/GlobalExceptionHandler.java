package com.iaiaia.backend.exception;

import java.sql.SQLException;

import org.hibernate.TransactionException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;

/**
 * Ponto único de tratamento de erros das rotas. A classe base já converte os erros do próprio
 * Spring MVC (validação, JSON inválido, método não permitido...) em ProblemDetail.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ApiException.class)
	public ProblemDetail handleApi(ApiException ex) {
		return ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
	}

	@ExceptionHandler({ DataAccessResourceFailureException.class, CannotCreateTransactionException.class })
	public ProblemDetail handleDatabaseUnavailable(Exception ex) {
		log.error("Banco de dados indisponível", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
				"Banco de dados indisponível. Tente novamente em instantes.");
	}

	@ExceptionHandler(JpaSystemException.class)
	public ProblemDetail handleJpaSystem(JpaSystemException ex) {
		return isConnectionLost(ex) ? handleDatabaseUnavailable(ex) : handleUnexpected(ex);
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception ex) {
		log.error("Erro não tratado", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro interno.");
	}

	@Override
	protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(status, "Rota não encontrada.");
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(status,
				"Método " + ex.getMethod() + " não permitido nesta rota.");
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	/** Reconhece a conexão que caiu no meio de uma transação, que o Spring não diferencia de outros erros. */
	private static boolean isConnectionLost(Throwable ex) {
		var transactionFailed = false;
		for (var cause = ex.getCause(); cause != null; cause = cause.getCause()) {
			if (cause instanceof TransactionException) {
				transactionFailed = true;
			}
			if (cause instanceof SQLException sqlException) {
				var state = sqlException.getSQLState();
				// Sem código: o commit ou rollback encontrou a conexão já fechada pelo pool.
				// 08: falha de conexão. 57P: PostgreSQL desligando ou reiniciando.
				return state == null ? transactionFailed : state.startsWith("08") || state.startsWith("57P");
			}
		}
		return false;
	}

}
