package edu.sst.filmfestivalsubmissionportal;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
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
class FailedRequestTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void rejectedProfileWritesChangeNothing() throws Exception {
		createProfile("kept-owner@example.test");
		int id = createProfile("kept@example.test");
		String url = "/api/profiles/" + id;

		send(put(url), profile("x", "kept@example.test")).andExpect(status().isBadRequest());
		send(put(url), profile("Changed", "KEPT-OWNER@example.test")).andExpect(status().isConflict());
		send(patch(url), "{\"name\":\"Changed\",\"email\":\"kept-owner@example.test\"}")
				.andExpect(status().isConflict());

		mvc.perform(get(url))
				.andExpect(jsonPath("$.name").value("Mira Sen"))
				.andExpect(jsonPath("$.email").value("kept@example.test"));
	}

	@Test
	void rejectedListingWritesChangeNothing() throws Exception {
		int ownerId = createProfile("listing-owner@example.test");
		int id = id(send(post("/api/listings"), listing("Night Market", ownerId)));
		String url = "/api/listings/" + id;

		send(put(url), listing("x", ownerId)).andExpect(status().isBadRequest());
		send(put(url), listing("Changed", 999999)).andExpect(status().isNotFound());
		send(patch(url), "{\"title\":\"Changed\",\"ownerId\":999999}").andExpect(status().isNotFound());

		mvc.perform(get(url))
				.andExpect(jsonPath("$.title").value("Night Market"))
				.andExpect(jsonPath("$.ownerId").value(ownerId));
	}

	@Test
	void writingToAMissingRecordReturns404() throws Exception {
		send(put("/api/profiles/999999"), profile("Mira Sen", "nobody@example.test")).andExpect(status().isNotFound());
		send(patch("/api/profiles/999999"), "{}").andExpect(status().isNotFound());
		send(put("/api/listings/999999"), listing("Night Market", 1)).andExpect(status().isNotFound());
		send(patch("/api/listings/999999"), "{}").andExpect(status().isNotFound());
	}

	@Test
	void findsDocumentaryFilmmakersAndFilms() throws Exception {
		int ownerId = createProfile("documentary@example.test");
		int id = id(send(post("/api/listings"), listing("Night Market", ownerId)));

		for (String url : new String[] {"/api/profiles/search", "/api/listings/search"}) {
			mvc.perform(get(url).param("tag", "Documentary"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.content[?(@.id == " + (url.contains("profiles") ? ownerId : id) + ")]")
							.exists());
		}
	}

	private int createProfile(String email) throws Exception {
		return id(send(post("/api/profiles"), profile("Mira Sen", email)));
	}

	private static String profile(String name, String email) {
		return """
				{"name":"%s","email":"%s","bio":"Filmmaker","tags":["documentary"]}""".formatted(name, email);
	}

	private static String listing(String title, int ownerId) {
		return """
				{"title":"%s","synopsis":"An evening market","tags":["documentary"],"ownerId":%d}"""
				.formatted(title, ownerId);
	}

	private static int id(ResultActions result) throws Exception {
		String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
		return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
