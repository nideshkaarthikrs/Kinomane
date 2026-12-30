package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.List;
import java.util.Optional;

/**
 * Each field has three states: {@code null} means it was left out and stays as it is, an empty {@code Optional}
 * means it was sent as {@code null} and is rejected, and a present value is checked and applied.
 */
@Getter
public class FilmEntryPatchRequest {

	private Optional<@NotBlank @Size(min = 2, max = 100) String> title;

	private Optional<@NotBlank @Size(min = 5, max = 1000) String> synopsis;

	private Optional<@NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String>> tags;

	private Optional<@NotNull @Positive Long> ownerId;

	public void setTitle(Optional<String> title) {
		this.title = title.map(Trim::text);
	}

	public void setSynopsis(Optional<String> synopsis) {
		this.synopsis = synopsis.map(Trim::text);
	}

	public void setTags(Optional<List<String>> tags) {
		this.tags = tags.map(Trim::all);
	}

	public void setOwnerId(Optional<Long> ownerId) {
		this.ownerId = ownerId;
	}
}
