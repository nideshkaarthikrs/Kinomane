package edu.sst.filmfestivalsubmissionportal.entity;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Stores tags in one canonical form: trimmed, lowercased, no blanks, no duplicates. */
final class TagNormalizer {

	private TagNormalizer() {
	}

	static Set<String> normalize(Collection<String> tags) {
		Set<String> result = new LinkedHashSet<>();
		if (tags == null) {
			return result;
		}
		tags.stream()
				.filter(Objects::nonNull)
				.map(tag -> tag.trim().toLowerCase(Locale.ROOT))
				.filter(tag -> !tag.isEmpty())
				.forEach(result::add);
		return result;
	}
}
