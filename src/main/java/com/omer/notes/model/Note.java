package com.omer.notes.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;


import java.time.Instant;


@Document(collection = "notes")
@Data
public class Note {
@Id
private String id;

private String ownerId;

private String rawText;

private String summary;

private NoteStatus status = NoteStatus.QUEUED;

private Instant createdAt = Instant.now();

private Instant updatedAt = Instant.now();

private int retries = 0;

@Indexed(unique = true, sparse = true)
private String idempotencyKey;
}