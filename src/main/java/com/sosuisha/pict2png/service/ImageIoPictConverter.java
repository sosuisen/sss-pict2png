package com.sosuisha.pict2png.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import javax.imageio.ImageIO;

import com.sosuisha.pict2png.domain.model.ConversionReport;
import com.sosuisha.pict2png.domain.service.PictConverter;

/**
 * Converts PICT files to PNG files with javax.imageio. The PICT reader comes
 * from the TwelveMonkeys ImageIO plugin.
 */
public class ImageIoPictConverter implements PictConverter {
    private static final String PICT_EXTENSION = ".pict";
    private static final String PNG_EXTENSION = ".png";

    private enum Outcome {
        CONVERTED, SKIPPED, FAILED
    }

    /**
     * {@inheritDoc}
     *
     * <p>A PICT file is a regular file whose name ends with {@code .pict},
     * in any case. The PNG file gets the same name with {@code .png}. A PICT
     * file is skipped when its PNG file already exists. A PICT file that
     * cannot be read is reported as failed. A folder that cannot be opened is
     * also put into the failed list. Files are processed in the order of
     * their paths.
     */
    @Override
    public ConversionReport convertFolders(List<Path> folders) {
        Objects.requireNonNull(folders, "folders must not be null");
        var converted = new ArrayList<Path>();
        var skipped = new ArrayList<Path>();
        var failed = new ArrayList<Path>();
        for (var folder : folders) {
            List<Path> picts;
            try {
                picts = pictFilesIn(folder);
            } catch (IOException e) {
                failed.add(folder);
                continue;
            }
            for (var pict : picts) {
                switch (convertFile(pict)) {
                    case CONVERTED -> converted.add(pict);
                    case SKIPPED -> skipped.add(pict);
                    case FAILED -> failed.add(pict);
                }
            }
        }
        return new ConversionReport(converted, skipped, failed);
    }

    private static List<Path> pictFilesIn(Path folder) throws IOException {
        try (var files = Files.list(folder)) {
            return files
                .filter(Files::isRegularFile)
                .filter(ImageIoPictConverter::hasPictExtension)
                .sorted()
                .toList();
        }
    }

    private static boolean hasPictExtension(Path file) {
        return file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(PICT_EXTENSION);
    }

    private static Outcome convertFile(Path pict) {
        var png = pngPathFor(pict);
        if (Files.exists(png)) { return Outcome.SKIPPED; }
        try {
            var image = ImageIO.read(pict.toFile());
            if (image == null) { return Outcome.FAILED; }
            writePng(image, png);
            return Outcome.CONVERTED;
        } catch (IOException | RuntimeException e) {
            // The PICT reader may throw a runtime exception on broken data.
            // One broken file must not stop the other files.
            return Outcome.FAILED;
        }
    }

    private static Path pngPathFor(Path pict) {
        var name = pict.getFileName().toString();
        var baseName = name.substring(0, name.length() - PICT_EXTENSION.length());
        return pict.resolveSibling(baseName + PNG_EXTENSION);
    }

    // Writes into a temporary file first and then renames it. A failed write
    // must not leave a broken PNG, because the next run would skip it.
    private static void writePng(BufferedImage image, Path png) throws IOException {
        // A file found in a folder always has a parent.
        var folder = Objects.requireNonNull(png.toAbsolutePath().getParent());
        var temp = Files.createTempFile(folder, ".pict2png-", ".tmp");
        try {
            if (!ImageIO.write(image, "png", temp.toFile())) {
                throw new IOException("no PNG writer is available");
            }
            Files.move(temp, png);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
