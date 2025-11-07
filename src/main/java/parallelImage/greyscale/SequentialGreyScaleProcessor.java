package parallelImage.greyscale;

import parallelImage.ImageProcessor;
import parallelImage.ProcessorResult;
import parallelImage.ProcessorTaskType;
import utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Sequential (non-parallel) implementation of Greyscale Image Processing
 * Used for performance comparison with parallel implementation
 *
 * @author : Your Name
 * @version : 1.0
 * @since : 07.11.25
 **/
public class SequentialGreyScaleProcessor implements ImageProcessor {

    @Override
    public ProcessorResult processImage(File imageFile) throws IOException {
        return processImage(imageFile, ProcessorTaskType.BLOCKING);
    }

    @Override
    public ProcessorResult processImage(File imageFile, ProcessorTaskType type) throws IOException {
        // Read the image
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
            int[] processedRow = greyscaleConversion(imgRgbArray, row);

            // Set the processed row back to the image
            for (int x = 0; x < image.getWidth(); x++) {
                image.setRGB(x, row, processedRow[x]);
            }
        }

        return new ProcessorResult(image);
    }

    /**
     * Converts a row of pixels to greyscale
     * Same logic as GreyscaleTask.greyscaleTask()
     *
     * @param imgRgbArray the image as 2D RGB array
     * @param rowIndex the row to process
     * @return processed row as int array
     */
    private int[] greyscaleConversion(int[][] imgRgbArray, int rowIndex) {
        int[] row = new int[imgRgbArray.length];

        for (int i = 0; i < row.length; i++) {
            int pixel = imgRgbArray[i][rowIndex];

            // Extract RGB components
            int red = (pixel >> 16) & 0xFF;
            int green = (pixel >> 8) & 0xFF;
            int blue = (pixel) & 0xFF;

            // Greyscale conversion (same formula as parallel version)
            int rgbRes = (int) (red * 0.21 + green * 0.72 + blue * 0.07);

            // Combine into RGB format
            row[i] = ((0xFF) << 24) |           // alpha
                    ((rgbRes & 0xFF) << 16) |   // red
                    ((rgbRes & 0xFF) << 8) |    // green
                    ((rgbRes & 0xFF));          // blue
        }

        return row;
    }
}