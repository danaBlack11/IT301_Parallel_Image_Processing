import parallelImage.ProcessorResult;
import parallelImage.ProcessorTaskType;
import parallelImage.greyscale.GreyScaleProcessor;
import parallelImage.greyscale.SequentialGreyScaleProcessor;

import javax.imageio.ImageIO;
import java.io.File;

/**
 * Comparison benchmark: Sequential vs Parallel Greyscale Processing
 */
public class PerformanceComparison {

    public static void main(String[] args) throws Exception {

        // Input image file - change this to your image
        File inputFile = new File("src/main/resources/images/custom/fike.jpg");

        if (!inputFile.exists()) {
            System.out.println("Error: Input file not found at " + inputFile.getAbsolutePath());
            System.out.println("Please update the file path in PerformanceComparison.java");
            return;
        }

        int threads = Runtime.getRuntime().availableProcessors();

        System.out.println("========================================");
        System.out.println("PERFORMANCE COMPARISON");
        System.out.println("Input: " + inputFile.getName());
        System.out.println("Threads: " + threads);
        System.out.println("========================================\n");

        // 1. Sequential Version
        System.out.println("1. SEQUENTIAL (Single Thread)");
        long t1 = System.currentTimeMillis();
        var sequential = new SequentialGreyScaleProcessor().processImage(inputFile);
        long sequentialTime = System.currentTimeMillis() - t1;
        ImageIO.write(sequential.getImage(), "png", new File("output_sequential.png"));
        System.out.println("   Time: " + sequentialTime + " ms\n");

        // 2. Parallel BLOCKING
        System.out.println("2. PARALLEL BLOCKING (" + threads + " threads)");
        long t2 = System.currentTimeMillis();
        var parallelBlocking = new GreyScaleProcessor(threads)
                .processImage(inputFile, ProcessorTaskType.BLOCKING);
        long blockingTime = System.currentTimeMillis() - t2;
        ImageIO.write(parallelBlocking.getImage(), "png", new File("output_parallel_blocking.png"));
        System.out.println("   Time: " + blockingTime + " ms\n");

        // 3. Parallel NON-BLOCKING
        System.out.println("3. PARALLEL NON-BLOCKING (" + threads + " threads)");
        long t3 = System.currentTimeMillis();
        var parallelNonBlocking = new GreyScaleProcessor(threads)
                .processImage(inputFile, ProcessorTaskType.NON_BLOCKING);
        long nonBlockingTime = System.currentTimeMillis() - t3;
        ImageIO.write(parallelNonBlocking.getImage(), "png", new File("output_parallel_nonblocking.png"));
        System.out.println("   Time: " + nonBlockingTime + " ms\n");

        // Summary
        System.out.println("========================================");
        System.out.println("RESULTS:");
        System.out.println("  Sequential:         " + sequentialTime + " ms");
        System.out.println("  Parallel Blocking:  " + blockingTime + " ms");
        System.out.println("  Parallel NonBlock:  " + nonBlockingTime + " ms");
        System.out.println("\nSPEEDUP:");
        System.out.println("  Blocking:     " + String.format("%.2fx", (double)sequentialTime/blockingTime));
        System.out.println("  Non-Blocking: " + String.format("%.2fx", (double)sequentialTime/nonBlockingTime));
        System.out.println("========================================");
        System.out.println("\nProcessing complete! Check output files.");
    }
}