package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.controller.FilmmakerProfileController;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.exception.GlobalExceptionHandler;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Errors that no real request can cause yet, raised by a stubbed service. */
class GlobalExceptionHandlerTests {

	private final FilmmakerProfileService service = mock(FilmmakerProfileService.class);

	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new FilmmakerProfileController(service))
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();

	@Test
	void unexpectedExceptionReturnsSafe500() throws Exception {
		when(service.findById(1L)).thenThrow(new IllegalStateException("password=secret"));

		mvc.perform(get("/api/profiles/1"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.status").value(500))
				.andExpect(jsonPath("$.message").value("Internal server error"))
				.andExpect(jsonPath("$.path").value("/api/profiles/1"))
				.andExpect(jsonPath("$.errors").isEmpty());
	}

	@Test
	void invalidRequestFromTheServiceReturns400() throws Exception {
		when(service.findById(1L)).thenThrow(new InvalidRequestException("tag must not be blank"));

		mvc.perform(get("/api/profiles/1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("tag must not be blank"))
				.andExpect(jsonPath("$.errors").isEmpty());
	}

	@Test
	void constraintViolationReportsEachName() throws Exception {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var violations = factory.getValidator()
					.validate(new FilmmakerProfileCreateRequest("Mira", "a@example.test", "Filmmaker", null));
			when(service.findById(1L)).thenThrow(new ConstraintViolationException(violations));
		}

		mvc.perform(get("/api/profiles/1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.tags").isString());
	}
}
