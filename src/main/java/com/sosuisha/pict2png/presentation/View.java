package com.sosuisha.pict2png.presentation;

import java.util.Locale;

import javafx.scene.Scene;
import javafx.stage.StageStyle;

/**
 * A view that provides a scene and a window title.
 */
public interface View {
    /**
     * Returns the scene of this view.
     *
     * @return scene of this view
     */
    Scene getScene();

    /**
     * Returns the window title of this view.
     *
     * @return window title
     */
    String getTitle();

    /**
     * Returns the window style for this view. On Windows it is
     * {@link StageStyle#EXTENDED}, and the view draws its own header bar. On
     * other systems it is {@link StageStyle#DECORATED}.
     *
     * @return style of the window of this view
     */
    default StageStyle stageStyle() {
        var os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.startsWith("windows") ? StageStyle.EXTENDED : StageStyle.DECORATED;
    }
}
