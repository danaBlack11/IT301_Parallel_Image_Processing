package parallelImage.brightness;

import parallelImage.ImageProcessor;
import parallelImage.ProcessorResult;
import parallelImage.ProcessorTaskType;
import utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Sequential (non-parallel) implementation of Brightness Adjustment
 * Used for performance comparison with parallel implementation
 *
 * @author : Your Name
 * @version : 1.0
 * @since : 07.11.25
 **/
public class SequentialBrightnessProcessor implements ImageProcessor {

    private final double brightness;

    public SequentialBrightnessProcessor(double brightness) {
        this.brightness = brightness;
    }

    @Override
    public ProcessorResult processImage(File imageFile) throws IOException {
        return processImage(imageFile, ProcessorTaskType.BLOCKING);
    }

    @Override
    public ProcessorResult processImage(File imageFile, ProcessorTaskType type) throws IOException {
        BufferedImage image = ImageIO.read(imageFile);
        return processImage(image, type);
    }

    @Override
    public ProcessorResult processImage(BufferedImage image) {
        return processImage(image, ProcessorTaskType.BLOCKING);
    }

    @Override
    public ProcessorResult processImage(BufferedImage image, ProcessorTaskType type) {
        // Convert image to RGB array
        int[][] imgRgbArray = ImageUtils.imageToRgbArray(image);

        // Process entire image sequentially (no threads)
        for (int row = 0; row < image.getHeight(); row++) {
            int[] processedRow = brightnessConversion(imgRgbArray, row, brightness);

            // Set the processed row back to the image
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, row, processedRow[x]);
            }
        }

        return new ProcessorResult(image);
    }

    /**
     * Adjusts brightness of a row of pixels
     * Same logic as BrightnessTask.brightnessTask()
     *
     * @param imgRgbArray the image as 2D RGB array
     * @param rowIndex the row to process
     * @param brightness brightness multiplier
     * @return processed row as int array
     */
    private int[] brightnessConversion(int[][] imgRgbArray, int rowIndex, double brightness) {
        int[] row = new int[imgRgbArray.length];

        for (int i = 0; i < row.length; i++) {
            int pixel = imgRgbArray[i][rowIndex];

            // Extract RGB components
            int red = (pixel >> 16) & 0xFF;
            int green = (pixel >> 8) & 0xFF;
            int blue = (pixel) & 0xFF;

            // Increase brightness
            red *= brightness;
            green *= brightness;
            blue *= brightness;

            // Truncate to valid range [0, 255]
            red = Math.min(Math.max(red, 0), 255);
            green = Math.min(Math.max(green, 0), 255);
            blue = Math.min(Math.max(blue, 0), 255);

            // Combine into RGB format
            row[i] = (red << 16) | (green << 8) | blue;
        }

        return row;
    }
}