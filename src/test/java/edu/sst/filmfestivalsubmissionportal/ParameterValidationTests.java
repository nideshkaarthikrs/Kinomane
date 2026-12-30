package edu.sst.filmfestivalsubmissionportal;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ParameterValidationTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void idsMustBePositive() throws Exception {
		for (String base : new String[] {"/api/profiles/", "/api/listings/"}) {
			for (String id : new String[] {"0", "-1"}) {
				rejects(get(base + id), "id");
				rejects(patch(base + id).contentType(MediaType.APPLICATION_JSON).content("{}"), "id");
			}
		}
		rejects(put("/api/profiles/0").contentType(MediaType.APPLICATION_JSON).content("""
				{"name":"Mira Sen","email":"zero@example.test","bio":"Filmmaker","tags":[]}"""), "id");
		rejects(put("/api/listings/0").contentType(MediaType.APPLICATION_JSON).content("""
				{"title":"Night Market","synopsis":"An evening market","tags":[],"ownerId":1}"""), "id");
		rejects(get("/api/listings/by-owner/0"), "ownerId");
	}

	@Test
	void collectionRoutesCheckPageAndSize() throws Exception {
		for (String url : new String[] {"/api/profiles", "/api/profiles/search?tag=a",
				"/api/listings", "/api/listings/search?tag=a", "/api/listings/by-owner/999999"}) {
			rejects(get(url).param("page", "-1"), "page");
			rejects(get(url).param("page", "one"), "page");
			rejects(get(url).param("size", "0"), "size");
			rejects(get(url).param("size", "101"), "size");
		}
		mvc.perform(get("/api/profiles").param("page", "0").param("size", "100"))
				.andExpect(status().isOk());
		mvc.perform(get("/api/listings").param("size", "1"))
				.andExpect(status().isOk());
	}

	@Test
	void searchTagIsRequiredAndCheckedAfterTrimming() throws Exception {
		for (String url : new String[] {"/api/profiles/search", "/api/listings/search"}) {
			rejects(get(url), "tag");
			rejects(get(url).param("tag", ""), "tag");
			rejects(get(url).param("tag", "   "), "tag");
			rejects(get(url).param("tag", "t".repeat(41)), "tag");
			mvc.perform(get(url).param("tag", "  " + "t".repeat(40) + "  "))
					.andExpect(status().isOk());
		}
	}

	private void rejects(MockHttpServletRequestBuilder request, String parameter) throws Exception {
		mvc.perform(request)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + parameter).exists());
	}
}
