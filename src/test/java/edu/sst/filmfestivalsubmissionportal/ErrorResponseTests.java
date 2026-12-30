package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ErrorResponseTests {

	@Autowired
	private MockMvc mvc;

	@MockitoSpyBean
	private FilmmakerProfileRepository profiles;

	@Test
	void missingRecordsReturn404() throws Exception {
		expectError(mvc.perform(get("/api/profiles/999999")), 404, "/api/profiles/999999")
				.andExpect(jsonPath("$.message").value("Filmmaker profile 999999 not found"))
				.andExpect(jsonPath("$.errors").isEmpty());
		expectError(mvc.perform(get("/api/listings/999999")), 404, "/api/listings/999999")
				.andExpect(jsonPath("$.message").value("Film entry 999999 not found"));
		expectError(mvc.perform(get("/api/listings/by-owner/999999")), 404, "/api/listings/by-owner/999999")
				.andExpect(jsonPath("$.message").value("Filmmaker profile 999999 not found"));
	}

	@Test
	void invalidBodyReportsEachField() throws Exception {
		expectError(mvc.perform(json(post("/api/profiles"), """
				{"name":" ","email":"not-an-email"}""")), 400, "/api/profiles")
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.name").isString())
				.andExpect(jsonPath("$.errors.email").isString());
	}

	@Test
	void malformedRequestsReturn400() throws Exception {
		expectError(mvc.perform(json(post("/api/profiles"), "{\"name\":")), 400, "/api/profiles")
				.andExpect(jsonPath("$.errors").isEmpty());
		expectError(mvc.perform(get("/api/profiles/abc")), 400, "/api/profiles/abc")
				.andExpect(jsonPath("$.errors.id").isString());
		expectError(mvc.perform(get("/api/profiles/search")), 400, "/api/profiles/search")
				.andExpect(jsonPath("$.errors.tag").isString());
		expectError(mvc.perform(get("/api/listings/search").param("tag", " ")), 400, "/api/listings/search")
				.andExpect(jsonPath("$.message").value("tag must not be blank"));
	}

	@Test
	void frameworkErrorsKeepTheirStatus() throws Exception {
		expectError(mvc.perform(get("/api/nothing")), 404, "/api/nothing");
		expectError(mvc.perform(delete("/api/profiles/1")), 405, "/api/profiles/1")
				.andExpect(header().exists("Allow"));
		expectError(mvc.perform(post("/api/profiles").contentType(MediaType.TEXT_PLAIN).content("hello")),
				415, "/api/profiles");
		expectError(mvc.perform(get("/api/profiles").accept(MediaType.APPLICATION_XML)), 406, "/api/profiles");
	}

	/** The unique index is the backstop when two requests pass the email lookup at the same time. */
	@Test
	void duplicateEmailRejectedByTheDatabaseReturns409() throws Exception {
		mvc.perform(json(post("/api/profiles"), """
						{"name":"First","email":"race@example.test","bio":"Filmmaker","tags":[]}"""))
				.andExpect(status().isCreated());
		mvc.perform(json(post("/api/profiles"), """
						{"name":"Second","email":"race2@example.test","bio":"Filmmaker","tags":[]}"""))
				.andExpect(status().isCreated());
		long second = profiles.findByEmailIgnoreCase("race2@example.test").orElseThrow().getId();
		doReturn(Optional.empty()).when(profiles).findByEmailIgnoreCase(any());

		expectError(mvc.perform(json(post("/api/profiles"), """
				{"name":"Copy","email":"RACE@example.test","bio":"Filmmaker","tags":[]}""")), 409, "/api/profiles")
				.andExpect(jsonPath("$.message").value("Email is already in use"));
		expectError(mvc.perform(json(patch("/api/profiles/" + second), """
				{"email":"race@example.test","bio":"Filmmaker","tags":[]}""")), 409, "/api/profiles/" + second);
		mvc.perform(get("/api/profiles/" + second))
				.andExpect(jsonPath("$.email").value("race2@example.test"));
	}

	private static ResultActions expectError(ResultActions result, int code, String path) throws Exception {
		return result
				.andExpect(status().is(code))
				.andExpect(jsonPath("$.status").value(code))
				.andExpect(jsonPath("$.message").isNotEmpty())
				.andExpect(jsonPath("$.path").value(path))
				.andExpect(jsonPath("$.errors").isMap());
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}
}
