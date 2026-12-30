package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {

	/** Looks up a profile by contact email, ignoring case. Used to reject duplicate emails. */
	Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

	/** Profiles that have the given tag as a complete tag, ignoring case. Each profile appears once. */
	@Query(value = """
			select distinct p from FilmmakerProfile p
			join p.tags t
			where lower(t) = lower(trim(:tag))
			""", countQuery = """
			select count(distinct p) from FilmmakerProfile p
			join p.tags t
			where lower(t) = lower(trim(:tag))
			""")
	Page<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
