package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

	/** Film entries that have the given tag as a complete tag, ignoring case. Each entry appears once. */
	@Query("""
			select distinct f from FilmEntry f
			join f.tags t
			where lower(t) = lower(trim(:tag))
			order by f.id
			""")
	List<FilmEntry> findDistinctByTag(@Param("tag") String tag);

	/**
	 * Film entries owned by the given profile. Derived from the {@code owner} field.
	 * Callers check that the profile exists first, so an unknown owner can be told apart from one with no entries.
	 */
	List<FilmEntry> findByOwner_Id(Long ownerId);
}
