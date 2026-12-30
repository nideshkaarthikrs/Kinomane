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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class BodyValidationTests {

	private static final String ELEVEN_TAGS = "[\"a\",\"a\",\"a\",\"a\",\"a\",\"a\",\"a\",\"a\",\"a\",\"a\",\"a\"]";

	@Autowired
	private MockMvc mvc;

	@Test
	void createAndReplaceRequireEveryProfileField() throws Exception {
		int id = createProfile();

		for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[] {
				post("/api/profiles"), put("/api/profiles/" + id)}) {
			send(request, "{}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.name").exists())
					.andExpect(jsonPath("$.errors.email").exists())
					.andExpect(jsonPath("$.errors.bio").exists())
					.andExpect(jsonPath("$.errors.tags").exists());
		}
	}

	@Test
	void createAndReplaceRequireEveryListingField() throws Exception {
		int id = createListing(createProfile());

		for (MockHttpServletRequestBuilder request : new MockHttpServletRequestBuilder[] {
				post("/api/listings"), put("/api/listings/" + id)}) {
			send(request, "{}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.title").exists())
					.andExpect(jsonPath("$.errors.synopsis").exists())
					.andExpect(jsonPath("$.errors.tags").exists())
					.andExpect(jsonPath("$.errors.ownerId").exists());
		}
	}

	@Test
	void profileLimitsApplyToTrimmedValues() throws Exception {
		rejectsProfileValue("name", "\"  A  \"", "name");
		rejectsProfileValue("name", "\"" + "n".repeat(101) + "\"", "name");
		rejectsProfileValue("email", "\"" + "e".repeat(64) + "@" + ("d".repeat(63) + ".").repeat(3) + "test\"", "email");
		rejectsProfileValue("bio", "\"  1234  \"", "bio");
		rejectsProfileValue("bio", "\"" + "b".repeat(1001) + "\"", "bio");
		rejectsProfileValue("tags", ELEVEN_TAGS, "tags");
		rejectsProfileValue("tags", "[\"  \"]", "tags[0]");
		rejectsProfileValue("tags", "[null]", "tags[0]");
		rejectsProfileValue("tags", "[\"" + "t".repeat(41) + "\"]", "tags[0]");
	}

	@Test
	void surroundingSpacesAreRemovedBeforeCheckingAndStoring() throws Exception {
		String name = "n".repeat(100);

		send(post("/api/profiles"), """
				{"name":"  %s  ","email":"  trim@example.test  ","bio":"  12345  ","tags":["  %s  "]}"""
				.formatted(name, "t".repeat(40)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.email").value("trim@example.test"))
				.andExpect(jsonPath("$.bio").value("12345"))
				.andExpect(jsonPath("$.tags[0]").value("t".repeat(40)));
	}

	@Test
	void ownerIdMustBeAPositiveWholeNumber() throws Exception {
		int ownerId = createProfile();
		int id = createListing(ownerId);

		for (String bad : new String[] {"0", "-1"}) {
			send(post("/api/listings"), listing(bad))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.ownerId").exists());
			send(patch("/api/listings/" + id), "{\"ownerId\":" + bad + "}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.ownerId").exists());
		}
		send(post("/api/listings"), listing(ownerId + ".5")).andExpect(status().isBadRequest());
		send(patch("/api/listings/" + id), "{\"ownerId\":" + ownerId + ".5}").andExpect(status().isBadRequest());
	}

	@Test
	void profilePatchRejectsNullAndKeepsOmittedFields() throws Exception {
		int id = createProfile();
		String url = "/api/profiles/" + id;

		for (String field : new String[] {"name", "email", "bio", "tags"}) {
			send(patch(url), "{\"" + field + "\":null}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors." + field).exists());
		}
		send(patch(url), "{\"name\":\" A \"}").andExpect(status().isBadRequest());
		send(patch(url), "{\"bio\":\"Changed bio\",\"tags\":[\"  \"]}").andExpect(status().isBadRequest());
		send(patch(url), "{}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Mira Sen"))
				.andExpect(jsonPath("$.bio").value("Filmmaker"))
				.andExpect(jsonPath("$.tags[0]").value("drama"));
		send(patch(url), "{\"name\":\"  New Name  \",\"tags\":[]}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("New Name"))
				.andExpect(jsonPath("$.bio").value("Filmmaker"))
				.andExpect(jsonPath("$.tags").isEmpty());
	}

	@Test
	void listingPatchRejectsNullAndKeepsOmittedFields() throws Exception {
		int ownerId = createProfile();
		int id = createListing(ownerId);
		String url = "/api/listings/" + id;

		for (String field : new String[] {"title", "synopsis", "tags", "ownerId"}) {
			send(patch(url), "{\"" + field + "\":null}")
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors." + field).exists());
		}
		send(patch(url), "{\"synopsis\":\" 1234 \"}").andExpect(status().isBadRequest());
		send(patch(url), "{}").andExpect(status().isOk());
		mvc.perform(get(url))
				.andExpect(jsonPath("$.title").value("Night Market"))
				.andExpect(jsonPath("$.synopsis").value("An evening market"))
				.andExpect(jsonPath("$.ownerId").value(ownerId))
				.andExpect(jsonPath("$.tags[0]").value("short"));
		send(patch(url), "{\"tags\":[]}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Night Market"))
				.andExpect(jsonPath("$.tags").isEmpty());
	}

	/** Sends a valid profile with one field replaced and expects that field to be reported. */
	private void rejectsProfileValue(String field, String json, String errorKey) throws Exception {
		Map<String, String> fields = new LinkedHashMap<>(Map.of(
				"name", "\"Mira Sen\"",
				"email", "\"limits@example.test\"",
				"bio", "\"Filmmaker\"",
				"tags", "[]"));
		fields.put(field, json);
		String body = fields.entrySet().stream()
				.map(entry -> "\"" + entry.getKey() + "\":" + entry.getValue())
				.collect(Collectors.joining(",", "{", "}"));

		send(post("/api/profiles"), body)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors['" + errorKey + "']").exists());
	}

	private int createProfile() throws Exception {
		return id(send(post("/api/profiles"), """
				{"name":"Mira Sen","email":"%s@example.test","bio":"Filmmaker","tags":["drama"]}"""
				.formatted(UUID.randomUUID())));
	}

	private int createListing(int ownerId) throws Exception {
		return id(send(post("/api/listings"), listing(String.valueOf(ownerId))));
	}

	private static String listing(String ownerId) {
		return """
				{"title":"Night Market","synopsis":"An evening market","tags":["short"],"ownerId":%s}"""
				.formatted(ownerId);
	}

	private static int id(ResultActions result) throws Exception {
		String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
		return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
