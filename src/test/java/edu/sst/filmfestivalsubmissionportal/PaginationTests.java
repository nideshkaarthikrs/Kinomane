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

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class PaginationTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void profileSearchIsSplitIntoPagesSortedById() throws Exception {
		String tag = "page-profiles";
		int first = createProfile(tag);
		int second = createProfile(tag);
		int third = createProfile(tag);
		// Updating a row moves it in the table, so an unsorted query would no longer return it first
		send(patch("/api/profiles/" + first), "{\"bio\":\"Moved row\"}").andExpect(status().isOk());

		checkThreePages("/api/profiles/search?tag=" + tag, List.of(first, second, third));
	}

	@Test
	void listingSearchAndOwnerRoutesAreSplitIntoPagesSortedById() throws Exception {
		String tag = "page-listings";
		int ownerId = createProfile("owner");
		int first = createListing(ownerId, tag);
		int second = createListing(ownerId, tag);
		int third = createListing(ownerId, tag);
		send(patch("/api/listings/" + first), "{\"synopsis\":\"Moved row\"}").andExpect(status().isOk());

		checkThreePages("/api/listings/search?tag=" + tag, List.of(first, second, third));
		checkThreePages("/api/listings/by-owner/" + ownerId, List.of(first, second, third));
	}

	@Test
	void findAllReturnsTheFirstTenSortedById() throws Exception {
		int ownerId = createProfile("all");
		for (int i = 0; i < 11; i++) {
			createProfile("all");
			createListing(ownerId, "all");
		}

		for (String url : new String[] {"/api/profiles", "/api/listings"}) {
			String body = mvc.perform(get(url))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.page").value(0))
					.andExpect(jsonPath("$.size").value(10))
					.andExpect(jsonPath("$.first").value(true))
					.andExpect(jsonPath("$.last").value(false))
					.andReturn().getResponse().getContentAsString();
			List<Integer> ids = JsonPath.read(body, "$.content[*].id");
			assertThat(ids).hasSize(10).isSorted();
			assertThat(JsonPath.<Integer>read(body, "$.totalElements")).isGreaterThanOrEqualTo(11);
		}
	}

	@Test
	void noMatchesIsBothTheFirstAndTheLastPage() throws Exception {
		int ownerId = createProfile("no-listings");

		for (String url : new String[] {"/api/profiles/search?tag=unused",
				"/api/listings/search?tag=unused", "/api/listings/by-owner/" + ownerId}) {
			for (int page : new int[] {0, 3}) {
				mvc.perform(get(url).param("page", String.valueOf(page)))
						.andExpect(status().isOk())
						.andExpect(jsonPath("$.content").isEmpty())
						.andExpect(jsonPath("$.page").value(page))
						.andExpect(jsonPath("$.totalElements").value(0))
						.andExpect(jsonPath("$.totalPages").value(0))
						.andExpect(jsonPath("$.first").value(true))
						.andExpect(jsonPath("$.last").value(true));
			}
		}
	}

	@Test
	void theLargestPageNumberIsJustAnEmptyPage() throws Exception {
		int ownerId = createProfile("huge");
		createListing(ownerId, "huge");

		for (String url : new String[] {"/api/profiles", "/api/profiles/search?tag=huge",
				"/api/listings", "/api/listings/search?tag=huge", "/api/listings/by-owner/" + ownerId}) {
			mvc.perform(get(url).param("page", String.valueOf(Integer.MAX_VALUE)).param("size", "100"))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.content").isEmpty())
					.andExpect(jsonPath("$.page").value(Integer.MAX_VALUE))
					.andExpect(jsonPath("$.totalPages").value(1))
					.andExpect(jsonPath("$.last").value(true));
		}
	}

	private void checkThreePages(String url, List<Integer> ids) throws Exception {
		expectPage(url, 0, ids.subList(0, 2), true, false);
		expectPage(url, 1, ids.subList(2, 3), false, true);
		expectPage(url, 5, List.of(), false, true);
	}

	private void expectPage(String url, int page, List<Integer> ids, boolean first, boolean last) throws Exception {
		String body = mvc.perform(get(url).param("page", String.valueOf(page)).param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(page))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalElements").value(3))
				.andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.first").value(first))
				.andExpect(jsonPath("$.last").value(last))
				.andReturn().getResponse().getContentAsString();
		assertThat(JsonPath.<List<Integer>>read(body, "$.content[*].id")).isEqualTo(ids);
	}

	private int createProfile(String tag) throws Exception {
		return id(send(post("/api/profiles"), """
				{"name":"Mira Sen","email":"%s@example.test","bio":"Filmmaker","tags":["%s"]}"""
				.formatted(UUID.randomUUID(), tag)));
	}

	private int createListing(int ownerId, String tag) throws Exception {
		return id(send(post("/api/listings"), """
				{"title":"Night Market","synopsis":"An evening market","tags":["%s"],"ownerId":%d}"""
				.formatted(tag, ownerId)));
	}

	private static int id(ResultActions result) throws Exception {
		String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
		return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
