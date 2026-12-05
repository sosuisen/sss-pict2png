package com.sosuisha.pict2png.presentation.screens.main;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

import com.sosuisha.pict2png.domain.model.ConversionReport;
import com.sosuisha.pict2png.domain.service.PictConverter;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * ViewModel of the main screen.
 */
public class MainViewModel {
    private final PictConverter converter;
    private final Executor backgroundExecutor;
    private final Executor fxExecutor;
    private final StringProperty message = new SimpleStringProperty("");
    private final BooleanProperty converting = new SimpleBooleanProperty(false);

    /**
     * Creates the view model.
     *
     * @param converter          converter of PICT files
     * @param backgroundExecutor executor that runs the conversion away from
     *                           the FX application thread
     * @param fxExecutor         executor that runs on the FX application
     *                           thread
     * @throws NullPointerException if an argument is null
     */
    public MainViewModel(PictConverter converter, Executor backgroundExecutor,
        Executor fxExecutor) {
        this.converter = Objects.requireNonNull(converter, "converter must not be null");
        this.backgroundExecutor =
            Objects.requireNonNull(backgroundExecutor, "backgroundExecutor must not be null");
        this.fxExecutor = Objects.requireNonNull(fxExecutor, "fxExecutor must not be null");
    }

    /**
     * Returns whether a drop of these paths can start a conversion. It can
     * when no conversion is running and at least one path is a folder.
     *
     * @param paths dragged paths
     * @return true when the drop is accepted
     * @throws NullPointerException if paths is null
     */
    public boolean acceptsDrop(List<Path> paths) {
        Objects.requireNonNull(paths, "paths must not be null");
        return !converting.get() && paths.stream().anyMatch(Files::isDirectory);
    }

    /**
     * Converts the PICT files in the folders among the given paths. Paths
     * that are not folders are ignored. The conversion runs on the background
     * executor. Its result is put into the message on the FX executor.
     *
     * <p>An unexpected runtime exception during the conversion is thrown
     * again on the FX executor, so that the uncaught exception handler of the
     * FX application thread receives it.
     *
     * @param paths dropped paths
     * @throws NullPointerException if paths is null
     */
    public void convert(List<Path> paths) {
        Objects.requireNonNull(paths, "paths must not be null");
        var folders = paths.stream().filter(Files::isDirectory).toList();
        converting.set(true);
        message.set("変換中…");
        backgroundExecutor.execute(() -> {
            try {
                var report = converter.convertFolders(folders);
                fxExecutor.execute(() -> showReport(report));
            } catch (RuntimeException e) {
                // An exception here is a bug. It is thrown again on the FX
                // application thread, so that its uncaught exception handler
                // shows it.
                fxExecutor.execute(() -> {
                    converting.set(false);
                    message.set("");
                    throw e;
                });
            }
        });
    }

    private void showReport(ConversionReport report) {
        converting.set(false);
        message.set(messageOf(report));
    }

    private static String messageOf(ConversionReport report) {
        if (report.converted().isEmpty() && report.skipped().isEmpty()
            && report.failed().isEmpty()) {
            return "PICTファイルが見つかりませんでした";
        }
        var lines = new ArrayList<String>();
        lines.add("PNGに変換しました: " + report.converted().size() + "件");
        if (!report.skipped().isEmpty()) {
            lines.add("同じ名前のPNGがあるため、スキップしました: " + report.skipped().size() + "件");
        }
        if (!report.failed().isEmpty()) {
            lines.add("変換できませんでした: " + report.failed().size() + "件");
            report.failed().forEach(path -> lines.add("  " + path.getFileName()));
        }
        return String.join("\n", lines);
    }

    /**
     * Returns the message about the conversion.
     *
     * @return read-only property of the message
     */
    public ReadOnlyStringProperty messageProperty() {
        return message;
    }

    /**
     * Returns whether a conversion is running.
     *
     * @return read-only property that is true while converting
     */
    public ReadOnlyBooleanProperty convertingProperty() {
        return converting;
    }
}
