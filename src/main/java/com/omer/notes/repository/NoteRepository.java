package com.omer.notes.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.omer.notes.model.Note;
import com.omer.notes.model.NoteStatus;

public interface NoteRepository extends MongoRepository<Note, String> {
	List<Note> findByOwnerId(String ownerId);
	Optional<Note> findByIdempotencyKey(String key);
	List<Note> findByStatus(NoteStatus status);
	Page<Note> findByOwnerId(String id, Pageable pageable);
}