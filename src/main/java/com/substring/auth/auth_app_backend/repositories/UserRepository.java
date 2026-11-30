package com.substring.auth.auth_app_backend.repositories;

import com.substring.auth.auth_app_backend.entities.User;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.*;

public interface UserRepository extends JpaRepository<User, UUID> {//isme format hota hai entity ka name aur uski id ka type
    Optional<User> findByEmail(String email);//findBy likho aur uke piche kaunsi poperty use kroge wo likho


    @Override//this below is to prevent from the N+1 query************ very important
@EntityGraph(attributePaths = {"roles"})
    @NonNull
  List<User> findAll();
    boolean existsByEmail(String email);
}
