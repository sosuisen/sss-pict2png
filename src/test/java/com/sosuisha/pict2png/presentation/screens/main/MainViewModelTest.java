package com.sosuisha.pict2png.presentation.screens.main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executor;

import com.sosuisha.pict2png.domain.model.ConversionReport;
import com.sosuisha.pict2png.domain.service.PictConverter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainViewModelTest {
    // Runs the task at once on the calling thread.
    private static final Executor DIRECT = Runnable::run;

    private static MainViewModel viewModelWith(PictConverter converter) {
        return new MainViewModel(converter, DIRECT, DIRECT);
    }

    @Test
    @DisplayName("ドロップしたフォルダーを変換し、変換した件数を表示する")
    void dropped_folder_is_converted_and_the_count_is_shown(@TempDir Path folder) {
        var pict = folder.resolve("sample.pict");
        var viewModel = viewModelWith(
            folders -> new ConversionReport(
                folders.equals(List.of(folder)) ? List.of(pict) : List.of(), List.of(), List.of()
            )
        );

        viewModel.convert(List.of(folder));

        assertEquals("PNGに変換しました: 1件", viewModel.messageProperty().get());
    }
}
