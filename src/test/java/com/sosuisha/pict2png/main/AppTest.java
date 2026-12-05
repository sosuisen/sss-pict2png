package com.sosuisha.pict2png.main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sosuisha.pict2png.presentation.screens.main.MainView;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import javafx.stage.Stage;

@ExtendWith(ApplicationExtension.class)
class AppTest {
    @Start
    void start(Stage ignored) {
        // The stage of TestFX is reused and refuses initStyle, so a new
        // stage is used.
        new App().start(new Stage());
    }

    @Test
    @DisplayName("起動すると、メイン画面が開く")
    void main_view_opens_on_start(FxRobot robot) {
        assertEquals(MainView.class, App.FIRST_VIEW);
        assertEquals(1, robot.lookup("#dropArea").queryAll().size());
    }
}
