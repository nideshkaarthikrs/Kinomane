package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

/** Trims request text before it is validated. A missing value stays missing. */
final class Trim {

	private Trim() {
	}

	static String text(String value) {
		return value == null ? null : value.trim();
	}

	static List<String> all(List<String> values) {
		return values == null ? null : values.stream().map(Trim::text).toList();
	}
}
