package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "film_entry")
@Getter
@Setter
@NoArgsConstructor
public class FilmEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(length = 4000)
	private String synopsis;

	@ElementCollection
	@CollectionTable(name = "film_entry_tags", joinColumns = @JoinColumn(name = "film_entry_id"))
	@Column(name = "tag", nullable = false, length = 50)
	@Setter(lombok.AccessLevel.NONE)
	private Set<String> tags = new LinkedHashSet<>();

	/** The filmmaker profile that owns this entry; every entry must have one. */
	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "filmmaker_id", nullable = false)
	private FilmmakerProfile owner;

	/** Replaces the tags, storing each one trimmed and lowercased so tag search can ignore case. */
	public void setTags(Collection<String> newTags) {
		tags.clear();
		tags.addAll(TagNormalizer.normalize(newTags));
	}
}
