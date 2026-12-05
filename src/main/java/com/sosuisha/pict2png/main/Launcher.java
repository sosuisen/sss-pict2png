package com.sosuisha.pict2png.main;

import javafx.application.Application;

/**
 * Entry point of the application. It starts the JavaFX runtime from the
 * class path.
 */
public final class Launcher {
    private Launcher() {}

    /**
     * Application entry point.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
