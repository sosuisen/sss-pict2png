package com.sosuisha.pict2png.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Test helper that draws sample images and writes them as PICT files.
 */
final class TestImages {
    private static final int WIDTH = 4;
    private static final int HEIGHT = 3;

    private TestImages() {}

    /**
     * Returns a small image in which every pixel has a different color.
     *
     * @return the sample image
     */
    static BufferedImage sample() {
        var image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                image.setRGB(x, y, (x * 60) << 16 | (y * 100) << 8 | (x + y) * 30);
            }
        }
        return image;
    }

    /**
     * Writes the image as a PICT file.
     *
     * @param file  path of the PICT file to write
     * @param image image to write
     * @throws IOException if the file cannot be written
     */
    static void writePict(Path file, BufferedImage image) throws IOException {
        if (!ImageIO.write(image, "PICT", file.toFile())) {
            throw new IOException("no PICT writer is registered");
        }
    }

    /**
     * Checks that the two images have the same size and the same RGB
     * colors.
     *
     * @param expected expected image
     * @param actual   actual image
     */
    static void assertSameRgb(BufferedImage expected, BufferedImage actual) {
        assertEquals(expected.getWidth(), actual.getWidth(), "width");
        assertEquals(expected.getHeight(), actual.getHeight(), "height");
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                assertEquals(
                    expected.getRGB(x, y) & 0xFFFFFF,
                    actual.getRGB(x, y) & 0xFFFFFF,
                    "pixel at " + x + "," + y
                );
            }
        }
    }
}
