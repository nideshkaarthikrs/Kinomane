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
class FilmmakerProfileApiTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void createsAndReadsAProfile() throws Exception {
		int id = createProfile("read@example.test", "read-tag");

		mvc.perform(get("/api/profiles/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Mira Sen"))
				.andExpect(jsonPath("$.email").value("read@example.test"))
				.andExpect(jsonPath("$.tags[0]").value("read-tag"));
		mvc.perform(get("/api/profiles").param("size", "100"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id == " + id + ")]").exists());
	}

	@Test
	void replaceSetsTheFullStateAndPatchKeepsTheRest() throws Exception {
		int id = createProfile("update@example.test", "update-tag");

		mvc.perform(json(put("/api/profiles/" + id), """
						{"name":"New Name","email":"update@example.test","bio":"Replaced","tags":[]}"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.name").value("New Name"))
				.andExpect(jsonPath("$.bio").value("Replaced"))
				.andExpect(jsonPath("$.tags").isEmpty());

		mvc.perform(json(patch("/api/profiles/" + id), """
						{"bio":"Patched"}"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("New Name"))
				.andExpect(jsonPath("$.email").value("update@example.test"))
				.andExpect(jsonPath("$.bio").value("Patched"));
	}

	@Test
	void searchMatchesWholeTagsIgnoringCase() throws Exception {
		createProfile("search@example.test", "Search-Tag");

		mvc.perform(get("/api/profiles/search").param("tag", "SEARCH-tag"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mvc.perform(get("/api/profiles/search").param("tag", "search"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isEmpty());
	}

	@Test
	void rejectsBadInputMissingProfilesAndDuplicateEmails() throws Exception {
		createProfile("taken@example.test", "error-tag");
		int other = createProfile("other@example.test", "error-tag");

		mvc.perform(json(post("/api/profiles"), """
						{"name":" ","email":"not-an-email"}"""))
				.andExpect(status().isBadRequest());
		mvc.perform(json(patch("/api/profiles/" + other), """
						{"name":"  "}"""))
				.andExpect(status().isBadRequest());
		mvc.perform(get("/api/profiles/999999"))
				.andExpect(status().isNotFound());
		mvc.perform(json(post("/api/profiles"), """
						{"name":"Copy","email":"TAKEN@example.test","bio":"Filmmaker","tags":[]}"""))
				.andExpect(status().isConflict());
		mvc.perform(json(patch("/api/profiles/" + other), """
						{"email":"taken@example.test"}"""))
				.andExpect(status().isConflict());
	}

	private int createProfile(String email, String tag) throws Exception {
		String body = mvc.perform(json(post("/api/profiles"), """
						{"name":"Mira Sen","email":"%s","bio":"Filmmaker","tags":["%s"]}""".formatted(email, tag)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}
}
