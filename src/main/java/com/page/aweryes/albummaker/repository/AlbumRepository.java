package com.page.aweryes.albummaker.repository;

import com.page.aweryes.albummaker.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface AlbumRepository extends JpaRepository<Album, UUID> {

    @Query("select distinct a from Album a left join fetch a.tracks order by a.createdAt desc")
    List<Album> findAllWithTracksOrderByCreatedAtDesc();

    @Query("select a from Album a left join fetch a.tracks where a.id = :id")
    Optional<Album> findByIdWithTracks(@Param("id") UUID id);
}