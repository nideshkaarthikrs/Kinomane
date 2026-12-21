package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** A missing or null field is left as it is. Blank text is rejected; an empty tag list clears the tags. */
public record FilmEntryPatchRequest(
		@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 200) String title,
		@Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 4000) String synopsis,
		Set<@NotBlank @Size(max = 50) String> tags,
		Long ownerId) {
}
