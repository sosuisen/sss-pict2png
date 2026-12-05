package com.sosuisha.pict2png.presentation.screens.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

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

    @Test
    @DisplayName("スキップしたファイルの件数と、変換できなかったファイルの名前を表示する")
    void skipped_count_and_failed_file_names_are_shown(@TempDir Path folder) {
        var viewModel = viewModelWith(
            _ -> new ConversionReport(
                List.of(folder.resolve("a.pict")),
                List.of(folder.resolve("b.pict")),
                List.of(folder.resolve("c.pict"), folder.resolve("d.pict"))
            )
        );

        viewModel.convert(List.of(folder));

        assertEquals(
            """
            PNGに変換しました: 1件
            同じ名前のPNGがあるため、スキップしました: 1件
            変換できませんでした: 2件
              c.pict
              d.pict""",
            viewModel.messageProperty().get()
        );
    }

    @Test
    @DisplayName("PICTファイルが1つもなければ、見つからなかったと表示する")
    void message_says_no_pict_file_was_found(@TempDir Path folder) {
        var viewModel = viewModelWith(_ -> new ConversionReport(List.of(), List.of(), List.of()));

        viewModel.convert(List.of(folder));

        assertEquals("PICTファイルが見つかりませんでした", viewModel.messageProperty().get());
    }

    @Test
    @DisplayName("ドロップしたもののうち、フォルダーだけを変換する")
    void only_folders_among_dropped_paths_are_converted(@TempDir Path root) throws Exception {
        var folder = Files.createDirectory(root.resolve("folder"));
        var file = Files.writeString(root.resolve("sample.pict"), "");
        var received = new AtomicReference<List<Path>>(List.of());
        var viewModel = viewModelWith(folders -> {
            received.set(folders);
            return new ConversionReport(List.of(), List.of(), List.of());
        });

        viewModel.convert(List.of(file, folder));

        assertEquals(List.of(folder), received.get());
    }

    @Test
    @DisplayName("変換している間は、変換中であることを表示する")
    void converting_state_is_shown_while_converting(@TempDir Path folder) {
        var pending = new ArrayList<Runnable>();
        var viewModel = new MainViewModel(
            _ -> new ConversionReport(List.of(), List.of(), List.of()), pending::add, DIRECT
        );

        viewModel.convert(List.of(folder));

        assertTrue(viewModel.convertingProperty().get());
        assertEquals("変換中…", viewModel.messageProperty().get());

        pending.forEach(Runnable::run);

        assertFalse(viewModel.convertingProperty().get());
    }

    @Test
    @DisplayName("フォルダーを含むドロップは受け付け、ファイルだけのドロップは受け付けない")
    void drop_is_accepted_only_when_it_has_a_folder(@TempDir Path root) throws Exception {
        var folder = Files.createDirectory(root.resolve("folder"));
        var file = Files.writeString(root.resolve("sample.pict"), "");
        var viewModel = viewModelWith(_ -> new ConversionReport(List.of(), List.of(), List.of()));

        assertTrue(viewModel.acceptsDrop(List.of(file, folder)));
        assertFalse(viewModel.acceptsDrop(List.of(file)));
    }

    @Test
    @DisplayName("変換している間は、ドロップを受け付けない")
    void drop_is_not_accepted_while_converting(@TempDir Path folder) {
        var viewModel = new MainViewModel(
            _ -> new ConversionReport(List.of(), List.of(), List.of()), _ -> {
            }, DIRECT
        );
        viewModel.convert(List.of(folder));

        assertFalse(viewModel.acceptsDrop(List.of(folder)));
    }

    @Test
    @DisplayName("変換中の予期しない例外は、FXスレッドで投げ直され、変換中の状態は終わる")
    void unexpected_exception_is_thrown_again_on_the_fx_thread(@TempDir Path folder) {
        var fxThreadRan = new AtomicBoolean(false);
        Executor fxExecutor = task -> {
            fxThreadRan.set(true);
            task.run();
        };
        var viewModel = new MainViewModel(_ -> {
            throw new IllegalStateException("bug");
        }, DIRECT, fxExecutor);

        assertThrows(IllegalStateException.class, () -> viewModel.convert(List.of(folder)));
        assertTrue(fxThreadRan.get());
        assertFalse(viewModel.convertingProperty().get());
    }
}
