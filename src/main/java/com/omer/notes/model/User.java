package com.omer.notes.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "users")
@Data
public class User {
@Id
private String id;

@Indexed(unique = true)
private String email;

private String password;

private Role role;

private Instant createdAt = Instant.now();
}