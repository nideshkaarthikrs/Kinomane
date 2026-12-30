package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

/** One page of results. {@code page} starts at 0; the totals cover every match, not just this page. */
public record FilmEntryPageResponse(
		List<FilmEntryResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {
}
