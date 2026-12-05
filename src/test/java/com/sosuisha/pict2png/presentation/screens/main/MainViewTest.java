package com.sosuisha.pict2png.presentation.screens.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executor;

import com.sosuisha.pict2png.domain.model.ConversionReport;
import com.sosuisha.pict2png.presentation.WindowManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.stage.Stage;

@ExtendWith(ApplicationExtension.class)
class MainViewTest {
    // Runs the task at once on the calling thread.
    private static final Executor DIRECT = Runnable::run;

    @TempDir
    Path root;

    @Start
    void start(Stage ignored) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        var viewModel = new MainViewModel(
            folders -> new ConversionReport(
                folders.stream().map(folder -> folder.resolve("sample.pict")).toList(),
                List.of(),
                List.of()
            ),
            DIRECT,
            DIRECT
        );
        var windowManager = new WindowManager();
        windowManager.registerView(new MainView(viewModel));
        // The stage of TestFX is reused and refuses initStyle, so a new
        // stage is used.
        windowManager.showWindow(MainView.class, new Stage());
    }

    @Test
    @DisplayName("フォルダーのドラッグは受け付ける")
    void drag_with_a_folder_is_accepted(FxRobot robot) throws Exception {
        var folder = Files.createDirectory(root.resolve("folder"));
        var event = new DragEventStub(List.of(folder.toFile())).withType(DragEvent.DRAG_OVER);

        robot.interact(() -> Event.fireEvent(dropArea(robot), event));

        assertEquals(TransferMode.COPY, event.getAcceptedTransferMode());
    }

    @Test
    @DisplayName("ファイルだけのドラッグは受け付けない")
    void drag_with_only_files_is_not_accepted(FxRobot robot) throws Exception {
        var file = Files.writeString(root.resolve("sample.pict"), "");
        var event = new DragEventStub(List.of(file.toFile())).withType(DragEvent.DRAG_OVER);

        robot.interact(() -> Event.fireEvent(dropArea(robot), event));

        assertNull(event.getAcceptedTransferMode());
    }

    @Test
    @DisplayName("フォルダーをドロップすると変換し、結果を画面に表示する")
    void dropped_folder_is_converted_and_the_result_is_shown(FxRobot robot) throws Exception {
        var folder = Files.createDirectory(root.resolve("folder"));
        var event = new DragEventStub(List.<File>of(folder.toFile()))
            .withType(DragEvent.DRAG_DROPPED);

        robot.interact(() -> Event.fireEvent(dropArea(robot), event));

        assertTrue(event.isDropCompleted());
        assertEquals(
            "PNGに変換しました: 1件",
            robot.lookup("#messageLabel").queryAs(Label.class).getText()
        );
    }

    private static Node dropArea(FxRobot robot) {
        return robot.lookup("#dropArea").query();
    }
}
