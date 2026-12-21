package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** The full editable state of a profile: leaving out bio or tags clears them. */
public record FilmmakerProfileReplaceRequest(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Email @Size(max = 254) String email,
		@Size(max = 2000) String bio,
		Set<@NotBlank @Size(max = 50) String> tags) {
}
