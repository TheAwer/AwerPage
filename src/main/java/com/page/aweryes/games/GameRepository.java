package com.page.aweryes.games;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findAllByOrderByCreatedAtDesc();

    Optional<Game> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
