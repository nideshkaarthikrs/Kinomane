package edu.sst.filmfestivalsubmissionportal.exception;

import edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(FilmmakerProfileNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleFilmmakerProfileNotFound(
			FilmmakerProfileNotFoundException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(FilmEntryNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleFilmEntryNotFound(
			FilmEntryNotFoundException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(DuplicateFilmmakerProfileEmailException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateFilmmakerProfileEmail(
			DuplicateFilmmakerProfileEmailException exception, HttpServletRequest request) {
		return error(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(
			InvalidRequestException exception, HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, exception.getMessage(), request, Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleBodyValidation(
			MethodArgumentNotValidException exception, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		exception.getBindingResult().getFieldErrors()
				.forEach(field -> errors.merge(field.getField(), field.getDefaultMessage(), this::join));
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleParameterValidation(
			ConstraintViolationException exception, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		exception.getConstraintViolations().forEach(violation -> {
			// The path looks like "findAll.size"; only the last part is the parameter name
			String path = violation.getPropertyPath().toString();
			errors.merge(path.substring(path.lastIndexOf('.') + 1), violation.getMessage(), this::join);
		});
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class})
	public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception exception, HttpServletRequest request) {
		Map<String, String> errors = Map.of();
		if (exception instanceof MethodArgumentTypeMismatchException mismatch) {
			errors = Map.of(mismatch.getName(), "has the wrong type");
		} else if (exception instanceof MissingServletRequestParameterException missing) {
			errors = Map.of(missing.getParameterName(), "is required");
		}
		return error(HttpStatus.BAD_REQUEST, "Malformed request", request, errors);
	}

	/** Unknown route, wrong method or wrong media type: keep the status Spring gives them. */
	@ExceptionHandler({
			NoResourceFoundException.class,
			HttpRequestMethodNotSupportedException.class,
			HttpMediaTypeNotSupportedException.class,
			HttpMediaTypeNotAcceptableException.class})
	public ResponseEntity<ErrorResponse> handleFrameworkError(Exception exception, HttpServletRequest request) {
		var framework = (org.springframework.web.ErrorResponse) exception;
		HttpStatus status = HttpStatus.valueOf(framework.getStatusCode().value());
		ErrorResponse body = new ErrorResponse(
				status.value(), status.getReasonPhrase(), request.getRequestURI(), Map.of());
		// The headers carry details such as the Allow list of a 405
		return ResponseEntity.status(status)
				.headers(framework.getHeaders())
				.contentType(MediaType.APPLICATION_JSON)
				.body(body);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> catchAll(Exception exception, HttpServletRequest request) {
		log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), exception);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
	}

	private ResponseEntity<ErrorResponse> error(
			HttpStatusCode status, String message, HttpServletRequest request, Map<String, String> errors) {
		// Set the content type so the error is still JSON when the client asked for something else
		return ResponseEntity.status(status)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
	}

	private String join(String first, String second) {
		return first + "; " + second;
	}
}
