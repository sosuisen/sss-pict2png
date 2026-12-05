package com.sosuisha.pict2png.presentation.screens.alert;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Objects;

import io.github.sosuisen.jfxbuilder.controls.AlertBuilder;
import io.github.sosuisen.jfxbuilder.controls.TextAreaBuilder;
import javafx.scene.control.Alert.AlertType;

/**
 * Shows common dialogs.
 */
public final class AlertDialog {
    private AlertDialog() {}

    /**
     * Shows a dialog for an unexpected error, which is a bug. The dialog
     * holds the stack trace, so that the user can paste it into a bug report.
     * The dialog does not block.
     *
     * @param error the unexpected error
     * @throws NullPointerException if error is null
     */
    public static void showUnexpectedError(Throwable error) {
        Objects.requireNonNull(error, "error must not be null");
        var stackTrace = TextAreaBuilder.create()
            .id("stackTrace")
            .text(stackTraceOf(error))
            .editable(false)
            .wrapText(false)
            .build();
        var alert = AlertBuilder.create(AlertType.ERROR)
            .title("sss-pict2png")
            .headerText("予期しないエラーが起きました")
            .contentText("下の内容を、不具合の報告に貼り付けてください。")
            .build();
        alert.getDialogPane().setExpandableContent(stackTrace);
        alert.getDialogPane().setExpanded(true);
        alert.show();
    }

    private static String stackTraceOf(Throwable error) {
        var writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
