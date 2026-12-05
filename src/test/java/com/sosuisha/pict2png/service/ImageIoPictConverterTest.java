package com.sosuisha.pict2png.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImageIoPictConverterTest {
    private final ImageIoPictConverter converter = new ImageIoPictConverter();

    @Test
    @DisplayName("フォルダー内の.pictファイルは、同じフォルダーに同じ名前の.pngとして書き出される")
    void pict_file_is_written_as_png_with_the_same_name_in_the_same_folder(@TempDir Path folder)
        throws Exception {
        var image = TestImages.sample();
        var pict = folder.resolve("sample.pict");
        TestImages.writePict(pict, image);

        var report = converter.convertFolders(List.of(folder));

        assertEquals(List.of(pict), report.converted());
        TestImages.assertSameRgb(image, ImageIO.read(folder.resolve("sample.png").toFile()));
    }
}
