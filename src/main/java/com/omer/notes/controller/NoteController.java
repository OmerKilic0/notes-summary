package com.omer.notes.controller;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omer.notes.dto.CreateNoteRequest;
import com.omer.notes.model.Note;
import com.omer.notes.model.Role;
import com.omer.notes.model.User;
import com.omer.notes.repository.NoteRepository;
import com.omer.notes.service.SummarizerService;

@RestController
@RequestMapping("/notes")
public class NoteController {

	private final NoteRepository noteRepository;
	private final SummarizerService summarizerService;

	public NoteController(NoteRepository noteRepository, SummarizerService summarizerService) {
		this.noteRepository = noteRepository;
		this.summarizerService = summarizerService;
	}

	@PostMapping
	public ResponseEntity<Note> createNote(@RequestBody CreateNoteRequest request,
	                                       @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
	                                       @AuthenticationPrincipal User currentUser) {

	    if (idempotencyKey != null) {
	        Optional<Note> existing = noteRepository.findByIdempotencyKey(idempotencyKey);
	        if (existing.isPresent())
	            return ResponseEntity.ok(existing.get());
	    }

	    Note n = new Note();
	    n.setRawText(request.getRawText());
	    n.setOwnerId(currentUser.getId());
	    n.setCreatedAt(Instant.now());
	    n.setUpdatedAt(Instant.now());
	    n.setIdempotencyKey(idempotencyKey);
	    noteRepository.save(n);
	    
	    summarizerService.summarizeNoteAsync(n.getId());

	    return ResponseEntity.created(URI.create("/notes/" + n.getId())).body(n);
	}


	@GetMapping("/{id}")
	public ResponseEntity<Note> getNote(@PathVariable String id,
	                                    @AuthenticationPrincipal User currentUser) {

	    Note note = noteRepository.findById(id).orElseThrow();

	    if (currentUser.getRole() == Role.AGENT && !note.getOwnerId().equals(currentUser.getId())) {
	        return ResponseEntity.status(403).build();
	    }

	    return ResponseEntity.ok(note);
	}
	
	@GetMapping
	public ResponseEntity<Page<Note>> getNotes(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "5") int size,
	        @AuthenticationPrincipal User currentUser) {

	    Pageable pageable = PageRequest.of(page, size);
	    Page<Note> notes;

	    if (currentUser.getRole() == Role.ADMIN) {
	        notes = noteRepository.findAll(pageable);
	    } else {
	        notes = noteRepository.findByOwnerId(currentUser.getId(), pageable);
	    }

	    return ResponseEntity.ok(notes);
	}

}