package com.page.aweryes.games;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameType type;

    // Portada (mismo esquema que Photo: nombre guardado + original + content-type)
    private String coverStoredFilename;
    private String coverOriginalFilename;
    private String coverContentType;

    // Solo aplica a juegos HTML5: nombre del archivo de entrada dentro de
    // storage/games-html5/{slug}/ (normalmente "index.html")
    private String html5EntryFile;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameFile> files = new ArrayList<>();

    protected Game() {
        // JPA
    }

    public Game(String slug, String title, String description, GameType type) {
        this.slug = slug;
        this.title = title;
        this.description = description;
        this.type = type;
    }

    public Long getId() { return id; }

    public String getSlug() { return slug; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public GameType getType() { return type; }

    public String getCoverStoredFilename() { return coverStoredFilename; }
    public void setCoverStoredFilename(String coverStoredFilename) { this.coverStoredFilename = coverStoredFilename; }

    public String getCoverOriginalFilename() { return coverOriginalFilename; }
    public void setCoverOriginalFilename(String coverOriginalFilename) { this.coverOriginalFilename = coverOriginalFilename; }

    public String getCoverContentType() { return coverContentType; }
    public void setCoverContentType(String coverContentType) { this.coverContentType = coverContentType; }

    public String getHtml5EntryFile() { return html5EntryFile; }
    public void setHtml5EntryFile(String html5EntryFile) { this.html5EntryFile = html5EntryFile; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public List<GameFile> getFiles() { return files; }
}