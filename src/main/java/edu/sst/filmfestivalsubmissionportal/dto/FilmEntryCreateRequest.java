package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record FilmEntryCreateRequest(
		@NotBlank @Size(min = 2, max = 100) String title,
		@NotBlank @Size(min = 5, max = 1000) String synopsis,
		@NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags,
		@NotNull @Positive Long ownerId) {

	public FilmEntryCreateRequest {
		title = Trim.text(title);
		synopsis = Trim.text(synopsis);
		tags = Trim.all(tags);
	}
}
