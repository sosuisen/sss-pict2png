package com.sosuisha.pict2png.presentation.screens.alert;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;

import javafx.scene.control.TextArea;

@ExtendWith(ApplicationExtension.class)
class AlertDialogTest {
    @Test
    @DisplayName("予期しない例外のダイアログには、スタックトレースが出る")
    void unexpected_error_dialog_shows_the_stack_trace(FxRobot robot) {
        robot.interact(
            () -> AlertDialog.showUnexpectedError(new IllegalStateException("sample error"))
        );

        var stackTrace = robot.lookup("#stackTrace").queryAs(TextArea.class).getText();
        assertTrue(stackTrace.contains("IllegalStateException: sample error"));
    }
}
