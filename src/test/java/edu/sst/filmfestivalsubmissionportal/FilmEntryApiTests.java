package edu.sst.filmfestivalsubmissionportal;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class FilmEntryApiTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void createsAndReadsAListing() throws Exception {
		int ownerId = createProfile("entry-read@example.test");
		int id = createListing(ownerId, "read-short");

		mvc.perform(get("/api/listings/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Night Market"))
				.andExpect(jsonPath("$.ownerId").value(ownerId))
				.andExpect(jsonPath("$.tags[0]").value("read-short"));
		mvc.perform(get("/api/listings").param("size", "100"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id == " + id + ")]").exists());
	}

	@Test
	void replaceSetsTheFullStateAndPatchKeepsTheRest() throws Exception {
		int ownerId = createProfile("entry-update@example.test");
		int id = createListing(ownerId, "update-short");

		mvc.perform(json(put("/api/listings/" + id), """
						{"title":"New Title","synopsis":"Replaced","tags":[],"ownerId":%d}""".formatted(ownerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.synopsis").value("Replaced"))
				.andExpect(jsonPath("$.tags").isEmpty());

		mvc.perform(json(patch("/api/listings/" + id), """
						{"synopsis":"Patched"}"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("New Title"))
				.andExpect(jsonPath("$.ownerId").value(ownerId))
				.andExpect(jsonPath("$.synopsis").value("Patched"));
	}

	@Test
	void findsListingsByTagAndByOwner() throws Exception {
		int ownerId = createProfile("entry-search@example.test");
		int emptyOwnerId = createProfile("entry-empty@example.test");
		createListing(ownerId, "Search-Short");

		mvc.perform(get("/api/listings/search").param("tag", "SEARCH-short"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mvc.perform(get("/api/listings/search").param("tag", "nothing"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isEmpty());
		mvc.perform(get("/api/listings/by-owner/" + ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mvc.perform(get("/api/listings/by-owner/" + emptyOwnerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isEmpty());
		mvc.perform(get("/api/listings/by-owner/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsBadInputAndMissingRecords() throws Exception {
		mvc.perform(json(post("/api/listings"), """
						{"title":" "}"""))
				.andExpect(status().isBadRequest());
		mvc.perform(json(post("/api/listings"), """
						{"title":"Orphan","synopsis":"No owner","tags":[],"ownerId":999999}"""))
				.andExpect(status().isNotFound());
		mvc.perform(get("/api/listings/999999"))
				.andExpect(status().isNotFound());
		mvc.perform(get("/api/listings/not-a-number"))
				.andExpect(status().isBadRequest());
	}

	private int createProfile(String email) throws Exception {
		return create("/api/profiles", """
				{"name":"Mira Sen","email":"%s","bio":"Filmmaker","tags":[]}""".formatted(email));
	}

	private int createListing(int ownerId, String tag) throws Exception {
		return create("/api/listings", """
				{"title":"Night Market","synopsis":"An evening market","tags":["%s"],"ownerId":%d}""".formatted(tag, ownerId));
	}

	private int create(String path, String requestBody) throws Exception {
		String body = mvc.perform(json(post(path), requestBody))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}
}
