package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FilmmakerProfileService {

	private final FilmmakerProfileRepository profiles;

	@Transactional
	public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
		checkEmailIsFree(request.email(), null);

		FilmmakerProfile profile = new FilmmakerProfile();
		profile.setName(request.name());
		profile.setEmail(request.email());
		profile.setBio(request.bio());
		profile.setTags(request.tags());
		return toResponse(save(profile));
	}

	public FilmmakerProfilePageResponse findAll(int page, int size) {
		return toPageResponse(profiles.findAll(pageById(page, size)), page);
	}

	public FilmmakerProfileResponse findById(Long id) {
		return toResponse(getProfile(id));
	}

	@Transactional
	public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
		FilmmakerProfile profile = getProfile(id);
		checkEmailIsFree(request.email(), id);

		profile.setName(request.name());
		profile.setEmail(request.email());
		profile.setBio(request.bio());
		profile.setTags(request.tags());
		return toResponse(save(profile));
	}

	@Transactional
	public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
		FilmmakerProfile profile = getProfile(id);

		if (request.getEmail() != null) {
			String email = request.getEmail().orElseThrow();
			checkEmailIsFree(email, id);
			profile.setEmail(email);
		}
		if (request.getName() != null) {
			profile.setName(request.getName().orElseThrow());
		}
		if (request.getBio() != null) {
			profile.setBio(request.getBio().orElseThrow());
		}
		if (request.getTags() != null) {
			profile.setTags(request.getTags().orElseThrow());
		}
		return toResponse(save(profile));
	}

	public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
		if (tag.isBlank()) {
			throw new InvalidRequestException("tag must not be blank");
		}
		return toPageResponse(profiles.findDistinctByTag(tag, pageById(page, size)), page);
	}

	private FilmmakerProfile getProfile(Long id) {
		return profiles.findById(id)
				.orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
	}

	/** Rejects an email used by any profile other than the one being updated. */
	private void checkEmailIsFree(String email, Long currentId) {
		profiles.findByEmailIgnoreCase(email)
				.filter(other -> !other.getId().equals(currentId))
				.ifPresent(other -> {
					throw new DuplicateFilmmakerProfileEmailException();
				});
	}

	/**
	 * Writes the profile straight away, so that a duplicate email the lookup above missed (two requests at once)
	 * is reported here by the unique index instead of failing later at commit.
	 */
	private FilmmakerProfile save(FilmmakerProfile profile) {
		try {
			return profiles.saveAndFlush(profile);
		} catch (DataIntegrityViolationException exception) {
			if (exception.getMostSpecificCause().getMessage().contains("uk_filmmaker_profile_email")) {
				throw new DuplicateFilmmakerProfileEmailException();
			}
			throw exception;
		}
	}

	private Pageable pageById(int page, int size) {
		// The database offset is an int, so cap huge page numbers: they are empty pages either way
		return PageRequest.of(Math.min(page, Integer.MAX_VALUE / size), size, Sort.by("id"));
	}

	private FilmmakerProfilePageResponse toPageResponse(Page<FilmmakerProfile> result, int page) {
		return new FilmmakerProfilePageResponse(
				result.map(this::toResponse).getContent(),
				page,
				result.getSize(),
				result.getTotalElements(),
				result.getTotalPages(),
				result.getTotalElements() == 0 || result.isFirst(),
				!result.hasNext());
	}

	private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
		return new FilmmakerProfileResponse(
				profile.getId(),
				profile.getName(),
				profile.getEmail(),
				profile.getBio(),
				new LinkedHashSet<>(profile.getTags()));
	}
}
