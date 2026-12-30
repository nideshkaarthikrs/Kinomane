package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.Map;

/** The body of every error. {@code errors} maps field or parameter names to messages. */
public record ErrorResponse(
		int status,
		String message,
		String path,
		Map<String, String> errors) {
}
