package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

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

	public List<FilmmakerProfileResponse> findAll() {
		return profiles.findAll().stream().map(this::toResponse).toList();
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

	public List<FilmmakerProfileResponse> searchByTag(String tag) {
		if (tag.isBlank()) {
			throw new InvalidRequestException("tag must not be blank");
		}
		return profiles.findDistinctByTag(tag).stream().map(this::toResponse).toList();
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

	private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
		return new FilmmakerProfileResponse(
				profile.getId(),
				profile.getName(),
				profile.getEmail(),
				profile.getBio(),
				new LinkedHashSet<>(profile.getTags()));
	}
}
