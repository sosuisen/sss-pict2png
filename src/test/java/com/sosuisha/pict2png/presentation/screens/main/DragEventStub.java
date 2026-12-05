package com.sosuisha.pict2png.presentation.screens.main;

import java.io.File;
import java.util.List;
import java.util.Set;

import com.sun.javafx.scene.input.DragboardHelper;
import com.sun.javafx.tk.TKClipboard;
import org.jspecify.annotations.Nullable;

import javafx.event.EventType;
import javafx.scene.image.Image;
import javafx.scene.input.DataFormat;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.Pair;

/**
 * Test helper that makes a {@link DragEvent} with files in it.
 *
 * <p>Why this class exists: TestFX cannot do a real drag and drop in headless
 * mode. So a test makes the event by itself. Then it passes the event to a
 * handler, or fires it at a node with {@code Event.fireEvent}.
 *
 * <p>How it works: {@link DragEvent} is a final class. It only creates a {@link DragEvent}.
 * Call {@link #withType} to get one. The event holds a {@link Dragboard}. The
 * dragboard reads its data from a small in-memory {@link TKClipboard}. That
 * clipboard offers the files with {@link TransferMode#COPY}.
 *
 * <p>Rule: create and read the event on the FX application thread only. In a
 * test, wrap the call in {@code robot.interact}.
 *
 * <p>Warning: {@code DragboardHelper} and {@code TKClipboard} are JavaFX
 * internals ({@code com.sun.javafx.*}). They are not exported to normal code.
 * This works here because the project runs JavaFX on the class path, without
 * {@code module-info}. On the module path you would need two
 * {@code --add-exports} options: {@code javafx.graphics/com.sun.javafx.scene.input}
 * and {@code javafx.graphics/com.sun.javafx.tk}. These internals may change in
 * a new JavaFX release. Only this test helper uses them.
 */
class DragEventStub {
    private final List<File> files;

    /**
     * Creates the helper for the given files.
     *
     * @param files files and folders in the drag
     */
    DragEventStub(List<File> files) {
        this.files = List.copyOf(files);
    }

    /**
     * Returns an event of the given type. The event carries the files.
     * Use {@code DragEvent.DRAG_OVER} or {@code DragEvent.DRAG_DROPPED}.
     *
     * @param type type of the event
     * @return the event
     */
    DragEvent withType(EventType<DragEvent> type) {
        // Dragboard has no public constructor. In a real drag, the toolkit
        // creates it. Here the internal DragboardHelper creates it from our
        // clipboard.
        var dragboard = DragboardHelper.createDragboard(new FilesClipboard(files));
        return new DragEvent(
            type, dragboard, 0, 0, 0, 0, TransferMode.COPY, null, null, null
        );
    }

    /** A clipboard in memory. It holds a list of files. */
    private static final class FilesClipboard implements TKClipboard {
        private final List<File> files;

        FilesClipboard(List<File> files) {
            this.files = files;
        }

        @Override
        public Set<DataFormat> getContentTypes() {
            return Set.of(DataFormat.FILES);
        }

        @Override
        @SafeVarargs
        public final boolean putContent(Pair<DataFormat, Object>... content) {
            throw new UnsupportedOperationException("the stub is read-only");
        }

        @Override
        public @Nullable Object getContent(DataFormat dataFormat) {
            return DataFormat.FILES.equals(dataFormat) ? files : null;
        }

        @Override
        public boolean hasContent(DataFormat dataFormat) {
            return DataFormat.FILES.equals(dataFormat);
        }

        @Override
        public Set<TransferMode> getTransferModes() {
            return Set.of(TransferMode.COPY);
        }

        @Override
        public void setDragView(Image image) {}

        @Override
        public void setDragViewOffsetX(double offsetX) {}

        @Override
        public void setDragViewOffsetY(double offsetY) {}

        @Override
        public @Nullable Image getDragView() {
            return null;
        }

        @Override
        public double getDragViewOffsetX() {
            return 0;
        }

        @Override
        public double getDragViewOffsetY() {
            return 0;
        }
    }
}
