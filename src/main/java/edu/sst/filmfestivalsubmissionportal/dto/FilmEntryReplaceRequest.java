package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** The full editable state of an entry: leaving out synopsis or tags clears them. */
public record FilmEntryReplaceRequest(
		@NotBlank @Size(max = 200) String title,
		@Size(max = 4000) String synopsis,
		Set<@NotBlank @Size(max = 50) String> tags,
		@NotNull Long ownerId) {
}
