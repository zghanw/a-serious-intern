package com.folio.note;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {

	/** Spring Data writes the query from the method name: newest edit first. */
	List<Note> findAllByOrderByUpdatedAtDesc();
}
