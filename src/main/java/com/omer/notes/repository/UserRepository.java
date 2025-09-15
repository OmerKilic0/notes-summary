package com.omer.notes.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.omer.notes.model.Role;
import com.omer.notes.model.User;

public interface UserRepository extends MongoRepository<User, String> {
	Optional<User> findByEmail(String email);
	Optional<User> findByRole(Role role);
}