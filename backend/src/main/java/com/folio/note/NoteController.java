package com.folio.note;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST endpoints for notes. It talks to the repository directly: there are no business rules yet,
 * so a service layer would only pass calls through. Invalid input (400) and unknown ids (404)
 * become Problem Details responses through Spring's built-in handler.
 */
@RestController
@RequestMapping("/api/notes")
class NoteController {

	private final NoteRepository notes;

	NoteController(NoteRepository notes) {
		this.notes = notes;
	}

	@GetMapping
	List<NoteResponse> list() {
		return notes.findAllByOrderByUpdatedAtDesc().stream().map(NoteResponse::from).toList();
	}

	@GetMapping("/{id}")
	NoteResponse get(@PathVariable long id) {
		return NoteResponse.from(find(id));
	}

	@PostMapping
	ResponseEntity<NoteResponse> create(@Valid @RequestBody NoteRequest request) {
		Note saved = notes.save(new Note(request.title(), request.content()));
		return ResponseEntity.created(URI.create("/api/notes/" + saved.getId())).body(NoteResponse.from(saved));
	}

	@PutMapping("/{id}")
	NoteResponse update(@PathVariable long id, @Valid @RequestBody NoteRequest request) {
		Note note = find(id);
		note.edit(request.title(), request.content());
		return NoteResponse.from(notes.save(note));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@PathVariable long id) {
		notes.delete(find(id));
	}

	private Note find(long id) {
		return notes.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note " + id + " not found"));
	}
}
