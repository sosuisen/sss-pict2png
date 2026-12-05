package com.sosuisha.pict2png.service;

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
    @Override
    public ConversionReport convertFolders(List<Path> folders) {
        Objects.requireNonNull(folders, "folders must not be null");
        var converted = new ArrayList<Path>();
        var skipped = new ArrayList<Path>();
        var failed = new ArrayList<Path>();
        for (var folder : folders) {
            try (var files = Files.list(folder)) {
                for (var pict : files.filter(ImageIoPictConverter::isPict).toList()) {
                    var image = ImageIO.read(pict.toFile());
                    var name = pict.getFileName().toString();
                    var png =
                        pict.resolveSibling(name.substring(0, name.lastIndexOf('.')) + ".png");
                    if (Files.exists(png)) {
                        skipped.add(pict);
                        continue;
                    }
                    if (image == null) {
                        failed.add(pict);
                        continue;
                    }
                    ImageIO.write(image, "png", png.toFile());
                    converted.add(pict);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return new ConversionReport(converted, skipped, failed);
    }

    private static boolean isPict(Path file) {
        return file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pict");
    }
}
