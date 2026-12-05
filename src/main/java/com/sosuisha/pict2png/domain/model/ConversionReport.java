package com.sosuisha.pict2png.domain.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Result of converting the PICT files in some folders. Each list holds paths
 * of PICT files.
 *
 * @param converted PICT files that were converted to PNG
 * @param skipped   PICT files that were not converted, because a PNG with the
 *                  same name already exists
 * @param failed    PICT files that could not be converted
 */
public record ConversionReport(List<Path> converted, List<Path> skipped, List<Path> failed) {
    /**
     * Creates the report. The lists are copied.
     *
     * @throws NullPointerException if a list is null
     */
    public ConversionReport {
        converted = List.copyOf(Objects.requireNonNull(converted, "converted must not be null"));
        skipped = List.copyOf(Objects.requireNonNull(skipped, "skipped must not be null"));
        failed = List.copyOf(Objects.requireNonNull(failed, "failed must not be null"));
    }
}
