package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FilmEntryService {

	private final FilmEntryRepository entries;
	private final FilmmakerProfileRepository profiles;

	@Transactional
	public FilmEntryResponse create(FilmEntryCreateRequest request) {
		FilmEntry entry = new FilmEntry();
		entry.setOwner(getOwner(request.ownerId()));
		entry.setTitle(request.title());
		entry.setSynopsis(request.synopsis());
		entry.setTags(request.tags());
		return toResponse(entries.save(entry));
	}

	public List<FilmEntryResponse> findAll() {
		return entries.findAll().stream().map(this::toResponse).toList();
	}

	public FilmEntryResponse findById(Long id) {
		return toResponse(getEntry(id));
	}

	@Transactional
	public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
		FilmEntry entry = getEntry(id);

		entry.setOwner(getOwner(request.ownerId()));
		entry.setTitle(request.title());
		entry.setSynopsis(request.synopsis());
		entry.setTags(request.tags());
		return toResponse(entry);
	}

	@Transactional
	public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
		FilmEntry entry = getEntry(id);

		if (request.getOwnerId() != null) {
			entry.setOwner(getOwner(request.getOwnerId().orElseThrow()));
		}
		if (request.getTitle() != null) {
			entry.setTitle(request.getTitle().orElseThrow());
		}
		if (request.getSynopsis() != null) {
			entry.setSynopsis(request.getSynopsis().orElseThrow());
		}
		if (request.getTags() != null) {
			entry.setTags(request.getTags().orElseThrow());
		}
		return toResponse(entry);
	}

	public List<FilmEntryResponse> searchByTag(String tag) {
		if (tag.isBlank()) {
			throw new InvalidRequestException("tag must not be blank");
		}
		return entries.findDistinctByTag(tag).stream().map(this::toResponse).toList();
	}

	public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
		getOwner(ownerId);
		return entries.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
	}

	private FilmEntry getEntry(Long id) {
		return entries.findById(id)
				.orElseThrow(() -> new FilmEntryNotFoundException(id));
	}

	private FilmmakerProfile getOwner(Long ownerId) {
		return profiles.findById(ownerId)
				.orElseThrow(() -> new FilmmakerProfileNotFoundException(ownerId));
	}

	private FilmEntryResponse toResponse(FilmEntry entry) {
		return new FilmEntryResponse(
				entry.getId(),
				entry.getTitle(),
				entry.getSynopsis(),
				new LinkedHashSet<>(entry.getTags()),
				entry.getOwner().getId());
	}
}
