package com.folio.note;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * What a client may send to create or update a note. Only these two fields:
 * the id and timestamps are never taken from the client.
 */
public record NoteRequest(
		@NotBlank @Size(max = 120) String title,
		@NotNull @Size(max = 20_000) String content) {
}
