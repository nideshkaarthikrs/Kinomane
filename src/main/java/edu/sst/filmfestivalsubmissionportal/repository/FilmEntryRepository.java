package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

	/** Film entries that have the given tag as a complete tag, ignoring case. Each entry appears once. */
	@Query(value = """
			select distinct f from FilmEntry f
			join f.tags t
			where lower(t) = lower(trim(:tag))
			""", countQuery = """
			select count(distinct f) from FilmEntry f
			join f.tags t
			where lower(t) = lower(trim(:tag))
			""")
	Page<FilmEntry> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

	/**
	 * Film entries owned by the given profile. Derived from the {@code owner} field.
	 * Callers check that the profile exists first, so an unknown owner can be told apart from one with no entries.
	 */
	Page<FilmEntry> findByOwner_Id(Long ownerId, Pageable pageable);
}
