package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.List;
import java.util.Optional;

/**
 * Each field has three states: {@code null} means it was left out and stays as it is, an empty {@code Optional}
 * means it was sent as {@code null} and is rejected, and a present value is checked and applied.
 */
@Getter
public class FilmmakerProfilePatchRequest {

	private Optional<@NotBlank @Size(min = 2, max = 100) String> name;

	private Optional<@NotBlank @Email @Size(max = 254) String> email;

	private Optional<@NotBlank @Size(min = 5, max = 1000) String> bio;

	private Optional<@NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String>> tags;

	public void setName(Optional<String> name) {
		this.name = name.map(Trim::text);
	}

	public void setEmail(Optional<String> email) {
		this.email = email.map(Trim::text);
	}

	public void setBio(Optional<String> bio) {
		this.bio = bio.map(Trim::text);
	}

	public void setTags(Optional<List<String>> tags) {
		this.tags = tags.map(Trim::all);
	}
}
