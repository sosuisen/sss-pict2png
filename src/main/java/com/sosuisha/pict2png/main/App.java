package com.sosuisha.pict2png.main;

import java.util.Objects;

import com.sosuisha.pict2png.presentation.View;
import com.sosuisha.pict2png.presentation.WindowManager;
import com.sosuisha.pict2png.presentation.screens.alert.AlertDialog;
import com.sosuisha.pict2png.presentation.screens.main.MainView;
import com.sosuisha.pict2png.presentation.screens.main.MainViewModel;
import com.sosuisha.pict2png.service.ImageIoPictConverter;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * JavaFX application of sss-pict2png.
 */
public class App extends Application {
    /** Change this constant during development to open another window first. */
    static final Class<? extends View> FIRST_VIEW = MainView.class;

    /**
     * Composition root that wires the dependencies and shows the first window.
     *
     * @param stage the primary stage for this application
     * @throws NullPointerException if stage is null
     */
    @Override
    public void start(Stage stage) {
        Objects.requireNonNull(stage, "stage must not be null");
        Thread.currentThread().setUncaughtExceptionHandler((_, error) -> {
            error.printStackTrace();
            AlertDialog.showUnexpectedError(error);
        });
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        var viewModel = new MainViewModel(
            new ImageIoPictConverter(), task -> Thread.ofVirtual().start(task), Platform::runLater
        );
        var windowManager = new WindowManager();
        windowManager.registerView(new MainView(viewModel));
        windowManager.showWindow(FIRST_VIEW, stage);
    }
}
