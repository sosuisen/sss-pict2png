package com.sosuisha.pict2png.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import com.sosuisha.pict2png.domain.model.ConversionReport;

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

    @Test
    @DisplayName("変換したあとも、元の.pictファイルは残る")
    void source_pict_file_is_kept_after_conversion(@TempDir Path folder) throws Exception {
        var pict = folder.resolve("sample.pict");
        TestImages.writePict(pict, TestImages.sample());

        converter.convertFolders(List.of(folder));

        assertTrue(Files.exists(pict));
    }

    @Test
    @DisplayName("拡張子が大文字の.PICTも変換される")
    void pict_file_with_upper_case_extension_is_converted(@TempDir Path folder) throws Exception {
        var pict = folder.resolve("sample.PICT");
        TestImages.writePict(pict, TestImages.sample());

        var report = converter.convertFolders(List.of(folder));

        assertEquals(List.of(pict), report.converted());
        assertTrue(Files.exists(folder.resolve("sample.png")));
    }

    @Test
    @DisplayName("PICT以外のファイルは変換しない")
    void file_that_is_not_pict_is_not_converted(@TempDir Path folder) throws Exception {
        Files.writeString(folder.resolve("sample.txt"), "text");

        var report = converter.convertFolders(List.of(folder));

        assertEquals(new ConversionReport(List.of(), List.of(), List.of()), report);
        assertFalse(Files.exists(folder.resolve("sample.png")));
    }

    @Test
    @DisplayName("同じ名前のPNGが既にあれば、上書きせずにスキップする")
    void existing_png_is_not_overwritten_and_pict_is_skipped(@TempDir Path folder)
        throws Exception {
        var pict = folder.resolve("sample.pict");
        TestImages.writePict(pict, TestImages.sample());
        var png = folder.resolve("sample.png");
        Files.writeString(png, "existing");

        var report = converter.convertFolders(List.of(folder));

        assertEquals(new ConversionReport(List.of(), List.of(pict), List.of()), report);
        assertEquals("existing", Files.readString(png));
    }

    @Test
    @DisplayName("読めないPICTは失敗として報告し、残りのファイルの変換を続ける")
    void unreadable_pict_is_reported_as_failed_and_other_files_are_converted(
        @TempDir Path folder) throws Exception {
        var broken = folder.resolve("broken.pict");
        Files.writeString(broken, "not a picture");
        var pict = folder.resolve("sample.pict");
        TestImages.writePict(pict, TestImages.sample());

        var report = converter.convertFolders(List.of(folder));

        assertEquals(new ConversionReport(List.of(pict), List.of(), List.of(broken)), report);
        assertFalse(Files.exists(folder.resolve("broken.png")));
    }

    @Test
    @DisplayName("サブフォルダーの中のPICTは変換しない")
    void pict_file_in_subfolder_is_not_converted(@TempDir Path folder) throws Exception {
        var subfolder = Files.createDirectory(folder.resolve("sub"));
        TestImages.writePict(subfolder.resolve("sample.pict"), TestImages.sample());

        var report = converter.convertFolders(List.of(folder));

        assertEquals(new ConversionReport(List.of(), List.of(), List.of()), report);
        assertFalse(Files.exists(subfolder.resolve("sample.png")));
    }

    @Test
    @DisplayName("ドロップした複数のフォルダーを、順に変換する")
    void pict_files_in_several_folders_are_converted(@TempDir Path root) throws Exception {
        var first = Files.createDirectory(root.resolve("first"));
        var second = Files.createDirectory(root.resolve("second"));
        TestImages.writePict(first.resolve("a.pict"), TestImages.sample());
        TestImages.writePict(second.resolve("b.pict"), TestImages.sample());

        var report = converter.convertFolders(List.of(first, second));

        assertEquals(
            List.of(first.resolve("a.pict"), second.resolve("b.pict")), report.converted()
        );
    }

    @Test
    @DisplayName("開けないフォルダーは失敗として報告し、残りのフォルダーの変換を続ける")
    void folder_that_cannot_be_opened_is_reported_as_failed(@TempDir Path root) throws Exception {
        var missing = root.resolve("missing");
        var folder = Files.createDirectory(root.resolve("folder"));
        var pict = folder.resolve("sample.pict");
        TestImages.writePict(pict, TestImages.sample());

        var report = converter.convertFolders(List.of(missing, folder));

        assertEquals(new ConversionReport(List.of(pict), List.of(), List.of(missing)), report);
    }

    @Test
    @DisplayName("変換したあとのフォルダーには、作業用の一時ファイルが残らない")
    void no_temporary_file_is_left_after_conversion(@TempDir Path folder) throws Exception {
        TestImages.writePict(folder.resolve("sample.pict"), TestImages.sample());

        converter.convertFolders(List.of(folder));

        try (var files = Files.list(folder)) {
            assertEquals(
                List.of(folder.resolve("sample.pict"), folder.resolve("sample.png")),
                files.sorted().toList()
            );
        }
    }
}
