package com.folio.note;

import static org.assertj.core.api.Assertions.assertThat;

import com.folio.TestcontainersConfiguration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

/** Drives the notes API over HTTP against a real Postgres (Testcontainers). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class NotesApiTest {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	JsonMapper json;

	@Test
	void createReadUpdateDelete() {
		MvcTestResult created = post(Map.of("title", "Groceries", "content", "milk\neggs"));
		assertThat(created).hasStatus(HttpStatus.CREATED);
		long id = idOf(created);
		assertThat(created.getResponse().getHeader("Location")).endsWith("/api/notes/" + id);
		assertThat(body(created)).containsEntry("title", "Groceries");

		MvcTestResult read = mvc.get().uri("/api/notes/{id}", id).exchange();
		assertThat(read).hasStatusOk();
		assertThat(body(read)).containsEntry("title", "Groceries").containsEntry("content", "milk\neggs");

		MvcTestResult updated = put(id, Map.of("title", "Groceries (done)", "content", ""));
		assertThat(updated).hasStatusOk();
		Map<String, Object> note = body(updated);
		assertThat(note).containsEntry("title", "Groceries (done)").containsEntry("content", "");
		assertThat(Instant.parse((String) note.get("updatedAt")))
				.isAfter(Instant.parse((String) note.get("createdAt")));

		assertThat(mvc.delete().uri("/api/notes/{id}", id).exchange()).hasStatus(HttpStatus.NO_CONTENT);

		MvcTestResult gone = mvc.get().uri("/api/notes/{id}", id).exchange();
		assertThat(gone).hasStatus(HttpStatus.NOT_FOUND).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
		assertThat(body(gone)).containsEntry("detail", "Note " + id + " not found");
	}

	@Test
	void listsNewestEditFirst() {
		long a = idOf(post(Map.of("title", "A", "content", "")));
		long b = idOf(post(Map.of("title", "B", "content", "")));
		put(a, Map.of("title", "A edited", "content", ""));

		List<Long> ids = list().stream().map(n -> ((Number) n.get("id")).longValue()).toList();
		assertThat(ids.indexOf(a)).isLessThan(ids.indexOf(b));
	}

	@Test
	void rejectsBlankTitle() {
		assertThat(post(Map.of("title", "   ", "content", "x")))
				.hasStatus(HttpStatus.BAD_REQUEST)
				.hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
	}

	@Test
	void rejectsTooLongFields() {
		assertThat(post(Map.of("title", "t".repeat(121), "content", ""))).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(post(Map.of("title", "x", "content", "c".repeat(20_001)))).hasStatus(HttpStatus.BAD_REQUEST);
		assertThat(post(Map.of("title", "t".repeat(120), "content", ""))).hasStatus(HttpStatus.CREATED);
	}

	@Test
	void rejectsMissingContent() {
		assertThat(post(Map.of("title", "x"))).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void unknownIdIs404ForUpdateAndDelete() {
		MvcTestResult update = put(999_999, Map.of("title", "x", "content", ""));
		assertThat(update).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(body(update)).containsEntry("detail", "Note 999999 not found");

		MvcTestResult delete = mvc.delete().uri("/api/notes/999999").exchange();
		assertThat(delete).hasStatus(HttpStatus.NOT_FOUND);
		assertThat(body(delete)).containsEntry("detail", "Note 999999 not found");
	}

	@Test
	void keepsOddContentUnchanged() {
		String odd = "  <script>alert(1)</script>\n🙂 line two";
		long id = idOf(post(Map.of("title", "Odd", "content", odd)));

		assertThat(body(mvc.get().uri("/api/notes/{id}", id).exchange())).containsEntry("content", odd);
	}

	// --- helpers -------------------------------------------------------------

	private MvcTestResult post(Map<String, String> note) {
		return mvc.post().uri("/api/notes").contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(note)).exchange();
	}

	private MvcTestResult put(long id, Map<String, String> note) {
		return mvc.put().uri("/api/notes/{id}", id).contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(note)).exchange();
	}

	private List<Map<String, Object>> list() {
		MvcTestResult result = mvc.get().uri("/api/notes").exchange();
		assertThat(result).hasStatusOk();
		return json.readValue(text(result), List.class);
	}

	private Map<String, Object> body(MvcTestResult result) {
		return json.readValue(text(result), Map.class);
	}

	private long idOf(MvcTestResult created) {
		return ((Number) body(created).get("id")).longValue();
	}

	private static String text(MvcTestResult result) {
		try {
			return result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
		} catch (java.io.UnsupportedEncodingException e) {
			throw new IllegalStateException(e);
		}
	}
}
