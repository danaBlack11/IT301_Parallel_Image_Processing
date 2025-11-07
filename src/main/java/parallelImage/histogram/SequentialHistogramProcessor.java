package parallelImage.histogram;

import parallelImage.ImageProcessor;
import parallelImage.ProcessorResult;
import parallelImage.ProcessorTaskType;
import utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Sequential (non-parallel) implementation of Histogram Generation
 * Used for performance comparison with parallel implementation
 *
 * @author : Your Name
 * @version : 1.0
 * @since : 07.11.25
 **/
public class SequentialHistogramProcessor implements ImageProcessor {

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

        // Create histogram buckets
        Histogram histogram = new Histogram();
        int[] redBucket = histogram.getRedBucket();
        int[] greenBucket = histogram.getGreenBucket();
        int[] blueBucket = histogram.getBlueBucket();

        // Process entire image sequentially (no threads)
        // Same logic as HistogramBlockingTask
        for (int row = 0; row < image.getHeight(); row++) {
            for (int col = 0; col < image.getWidth(); col++) {
                Color c = new Color(imgRgbArray[col][row]);
                redBucket[c.getRed()] += 1;
                greenBucket[c.getGreen()] += 1;
                blueBucket[c.getBlue()] += 1;
            }
        }

        return new ProcessorResult(image, histogram);
    }
}