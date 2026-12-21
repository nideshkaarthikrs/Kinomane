package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** A missing or null field is left as it is. Blank text is rejected; an empty tag list clears the tags. */
public record FilmmakerProfilePatchRequest(
		@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 120) String name,
		@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Email @Size(max = 254) String email,
		@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 2000) String bio,
		Set<@NotBlank @Size(max = 50) String> tags) {
}
