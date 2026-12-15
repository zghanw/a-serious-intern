package com.folio.note;

import java.time.Instant;

/** What the API returns for a note: the public contract, kept separate from the table. */
public record NoteResponse(Long id, String title, String content, Instant createdAt, Instant updatedAt) {

	static NoteResponse from(Note note) {
		return new NoteResponse(note.getId(), note.getTitle(), note.getContent(), note.getCreatedAt(),
				note.getUpdatedAt());
	}
}
