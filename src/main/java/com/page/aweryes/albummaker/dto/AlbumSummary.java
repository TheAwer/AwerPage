package com.page.aweryes.albummaker.dto;

import java.util.List;
import java.util.UUID;

public record AlbumSummary(
        UUID id,
        String title,
        String description,
        String creatorName,
        List<String> previewTrackTitles,
        int trackCount
) {}