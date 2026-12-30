package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "filmmaker_profile")
@Getter
@Setter
@NoArgsConstructor
public class FilmmakerProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(length = 2000)
	private String bio;

	@ElementCollection
	@CollectionTable(name = "filmmaker_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
	@Column(name = "tag", nullable = false, length = 50)
	@Setter(lombok.AccessLevel.NONE)
	private Set<String> tags = new LinkedHashSet<>();

	/** Replaces the tags, storing each one trimmed and lowercased so tag search can ignore case. */
	public void setTags(Collection<String> newTags) {
		tags.clear();
		tags.addAll(TagNormalizer.normalize(newTags));
	}
}
