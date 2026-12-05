package com.sosuisha.pict2png.domain.service;

import java.nio.file.Path;
import java.util.List;

import com.sosuisha.pict2png.domain.model.ConversionReport;

/**
 * Converts the PICT files in folders to PNG files.
 */
public interface PictConverter {
    /**
     * Converts the PICT files directly in the given folders. Each PNG file is
     * written into the folder of its PICT file. The PICT files are kept.
     *
     * @param folders folders that hold PICT files
     * @return what happened to each PICT file
     * @throws NullPointerException if folders is null
     */
    ConversionReport convertFolders(List<Path> folders);
}
