package dev.sandbox.aws.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

	private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

	@Test
	void mapsResponseStatusExceptionToErrorResponse() {
		var response = exceptionHandler.handleResponseStatusException(
				new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid title"));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals(new ErrorResponse(400, "Bad Request", "Invalid title"), response.getBody());
	}

	@Test
	void hidesUnexpectedExceptionDetails() {
		var response = exceptionHandler.handleException(new IllegalStateException("internal detail"));

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals(new ErrorResponse(500, "Internal Server Error", "An unexpected error occurred"),
				response.getBody());
	}
}
