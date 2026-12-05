package com.sosuisha.pict2png.presentation.screens.main;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import com.sosuisha.pict2png.presentation.View;

import io.github.sosuisen.jfxbuilder.controls.LabelBuilder;
import io.github.sosuisen.jfxbuilder.graphics.HeaderBarBuilder;
import io.github.sosuisen.jfxbuilder.graphics.SceneBuilder;
import io.github.sosuisen.jfxbuilder.graphics.StackPaneBuilder;
import io.github.sosuisen.jfxbuilder.graphics.VBoxBuilder;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Priority;
import javafx.stage.StageStyle;

/**
 * View of the main screen. It asks the user to drop folders with PICT files.
 */
public class MainView implements View {
    private static final String TITLE = "sss-pict2png";
    private static final double WIDTH = 480;
    private static final double HEIGHT = 360;
    private static final double PADDING = 16;
    private static final double SPACING = 8;
    private static final String DROP_AREA_STYLE = """
                                                  -fx-border-color: -color-border-default;
                                                  -fx-border-style: dashed;
                                                  -fx-border-width: 2;
                                                  -fx-border-radius: 8;
                                                  """;

    private final MainViewModel viewModel;
    private final Scene scene;

    /**
     * Creates the view.
     *
     * @param viewModel view model of the main screen
     * @throws NullPointerException if viewModel is null
     */
    public MainView(MainViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel must not be null");
        this.scene = buildSceneGraph();
    }

    @Override
    public Scene getScene() {
        return scene;
    }

    @Override
    public String getTitle() {
        return TITLE;
    }

    private Scene buildSceneGraph() {
        var content = VBoxBuilder
            .withChildren(buildDropArea(), buildMessageLabel())
            .padding(new Insets(PADDING))
            .spacing(SPACING)
            .vGrowInVBox(Priority.ALWAYS)
            .build();
        var root = stageStyle() == StageStyle.EXTENDED
            ? VBoxBuilder.withChildren(buildHeaderBar(), content).build()
            : VBoxBuilder.withChildren(content).build();
        return SceneBuilder.withRoot(root).width(WIDTH).height(HEIGHT).build();
    }

    // The window has no title bar of the system in the EXTENDED style, so
    // the view draws the title itself.
    private static Node buildHeaderBar() {
        return HeaderBarBuilder.create()
            .id("headerBar")
            .left(
                LabelBuilder.create()
                    .text(TITLE)
                    .padding(new Insets(0, PADDING, 0, PADDING))
                    .build()
            )
            .build();
    }

    private Node buildDropArea() {
        return StackPaneBuilder
            .withChildren(
                LabelBuilder.create()
                    .text("PICTファイルの入ったフォルダーをドロップしてください")
                    .wrapText(true)
                    .build()
            )
            .id("dropArea")
            .style(DROP_AREA_STYLE)
            .vGrowInVBox(Priority.ALWAYS)
            .onDragOver(this::acceptDrag)
            .onDragDropped(this::convertDroppedFolders)
            .build();
    }

    private Node buildMessageLabel() {
        return LabelBuilder.create()
            .id("messageLabel")
            .wrapText(true)
            .textPropertyApply(prop -> prop.bind(viewModel.messageProperty()))
            .build();
    }

    private void acceptDrag(DragEvent event) {
        if (viewModel.acceptsDrop(droppedPaths(event))) {
            event.acceptTransferModes(TransferMode.COPY);
        }
        event.consume();
    }

    private void convertDroppedFolders(DragEvent event) {
        var paths = droppedPaths(event);
        var accepted = viewModel.acceptsDrop(paths);
        if (accepted) {
            viewModel.convert(paths);
        }
        event.setDropCompleted(accepted);
        event.consume();
    }

    private static List<Path> droppedPaths(DragEvent event) {
        var dragboard = event.getDragboard();
        if (!dragboard.hasFiles()) { return List.of(); }
        return dragboard.getFiles().stream().map(File::toPath).toList();
    }
}
