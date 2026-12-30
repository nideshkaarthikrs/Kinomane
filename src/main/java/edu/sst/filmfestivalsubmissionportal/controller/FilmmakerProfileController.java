package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class FilmmakerProfileController {

	private final FilmmakerProfileService profileService;

	/** Trims query parameters, so the tag rules apply to the trimmed value. */
	@InitBinder
	public void trimParameters(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(false));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FilmmakerProfileResponse create(@Valid @RequestBody FilmmakerProfileCreateRequest request) {
		return profileService.create(request);
	}

	@GetMapping
	public FilmmakerProfilePageResponse findAll(
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
		return profileService.findAll(page, size);
	}

	@GetMapping("/{id}")
	public FilmmakerProfileResponse findById(@PathVariable @Positive Long id) {
		return profileService.findById(id);
	}

	@PutMapping("/{id}")
	public FilmmakerProfileResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfileReplaceRequest request) {
		return profileService.replace(id, request);
	}

	@PatchMapping("/{id}")
	public FilmmakerProfileResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody FilmmakerProfilePatchRequest request) {
		return profileService.patch(id, request);
	}

	@GetMapping("/search")
	public FilmmakerProfilePageResponse searchByTag(
			@RequestParam @NotBlank @Size(max = 40) String tag,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
		return profileService.searchByTag(tag, page, size);
	}
}
