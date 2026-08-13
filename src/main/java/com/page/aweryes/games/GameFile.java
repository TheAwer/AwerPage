package com.page.aweryes.games;

import jakarta.persistence.*;

@Entity
@Table(name = "game_files")
public class GameFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GamePlatform platform;

    @Column(nullable = false)
    private String storedFilename;

    @Column(nullable = false)
    private String originalFilename;

    private String contentType;

    private long sizeBytes;

    protected GameFile() {
        // JPA
    }

    public GameFile(Game game, GamePlatform platform, String storedFilename,
                    String originalFilename, String contentType, long sizeBytes) {
        this.game = game;
        this.platform = platform;
        this.storedFilename = storedFilename;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
    }

    public Long getId() { return id; }

    public Game getGame() { return game; }

    public GamePlatform getPlatform() { return platform; }

    public String getStoredFilename() { return storedFilename; }

    public String getOriginalFilename() { return originalFilename; }

    public String getContentType() { return contentType; }

    public long getSizeBytes() { return sizeBytes; }
}

