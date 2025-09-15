package com.omer.notes.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.omer.notes.dto.SummaryResponse;
import com.omer.notes.model.Note;
import com.omer.notes.model.NoteStatus;
import com.omer.notes.repository.NoteRepository;

@Service
public class SummarizerService {

    private final NoteRepository noteRepository;
    private final WebClient webClient;

    public SummarizerService(NoteRepository noteRepository, WebClient.Builder webClientBuilder) {
        this.noteRepository = noteRepository;
        this.webClient = webClientBuilder.baseUrl("http://summary-api:5000").build();
    }

    @Async
    public void summarizeNoteAsync(String noteId) {
        Note note = noteRepository.findById(noteId).orElseThrow();

        try {
            note.setStatus(NoteStatus.PROCESSING);
            noteRepository.save(note);

            SummaryResponse response = webClient.post()
                    .uri("/summarize")
                    .bodyValue(Map.of("text", note.getRawText()))
                    .retrieve()
                    .bodyToMono(SummaryResponse.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            if (response != null && response.getSummary() != null && !response.getSummary().isEmpty()) {
                note.setSummary(response.getSummary());
                note.setStatus(NoteStatus.DONE);
            } else {
                note.setSummary("");
                note.setStatus(NoteStatus.FAILED);
            }

            note.setUpdatedAt(Instant.now());
            noteRepository.save(note);

        } catch (Exception e) {
            note.setStatus(NoteStatus.FAILED);
            note.setSummary("");
            noteRepository.save(note);
        }
    }
}