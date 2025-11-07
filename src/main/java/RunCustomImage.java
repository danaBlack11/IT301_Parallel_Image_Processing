import parallelImage.greyscale.GreyScaleProcessor;
import parallelImage.greyscale.SequentialGreyScaleProcessor;
import parallelImage.brightness.BrightnessProcessor;
import parallelImage.brightness.SequentialBrightnessProcessor;
import parallelImage.histogram.HistogramProcessor;
import parallelImage.histogram.SequentialHistogramProcessor;
import parallelImage.ProcessorResult;
import parallelImage.ProcessorTaskType;
import parallelImage.histogram.Histogram;

import java.io.File;
import javax.imageio.ImageIO;

public class RunCustomImage {
    public static void main(String[] args) throws Exception {
        // Your image path - CHANGE THIS TO YOUR IMAGE
        File myImage = new File("src/main/resources/images/custom/sunflower.jpg");

        if (!myImage.exists()) {
            System.out.println("Error: Image not found at " + myImage.getAbsolutePath());
            return;
        }

        // Extract filename without extension for output naming
        String inputFileName = myImage.getName();
        String baseName = inputFileName.substring(0, inputFileName.lastIndexOf('.'));

        // Optimal thread count: don't use all 32 cores for image processing
        // 8-12 threads is usually optimal for image processing tasks
        int availableCores = Runtime.getRuntime().availableProcessors();
        int threads = Math.min(8, availableCores); // Cap at 8 threads for optimal performance
        double brightnessMultiplier = 2.0; // 2x brighter

        System.out.println("Note: Using " + threads + " threads (out of " + availableCores +
                " available cores) for optimal performance");

        System.out.println("================================================");
        System.out.println("PARALLEL IMAGE PROCESSING - PERFORMANCE ANALYSIS");
        System.out.println("================================================");
        System.out.println("Input Image: " + inputFileName);
        System.out.println("CPU Cores Available: " + threads);
        System.out.println("================================================\n");

        // ============= GREYSCALE CONVERSION =============
        System.out.println("1. GREYSCALE CONVERSION");
        System.out.println("-------------------");

        // Sequential Greyscale
        System.out.print("   Sequential... ");
        long seqGreyStart = System.currentTimeMillis();
        var seqGreyscale = new SequentialGreyScaleProcessor()
                .processImage(myImage).getImage();
        long seqGreyTime = System.currentTimeMillis() - seqGreyStart;
        ImageIO.write(seqGreyscale, "png", new File(baseName + "_greyscale_sequential.png"));
        System.out.println(seqGreyTime + " ms");

        // Parallel Greyscale (Blocking)
        System.out.print("   Parallel (Blocking)... ");
        long parGreyBlockStart = System.currentTimeMillis();
        var parGreyscaleBlock = new GreyScaleProcessor(threads)
                .processImage(myImage, ProcessorTaskType.BLOCKING).getImage();
        long parGreyBlockTime = System.currentTimeMillis() - parGreyBlockStart;
        ImageIO.write(parGreyscaleBlock, "png", new File(baseName + "_greyscale_parallel_blocking.png"));
        System.out.println(parGreyBlockTime + " ms");

        // Parallel Greyscale (Non-Blocking)
        System.out.print("   Parallel (Non-Blocking)... ");
        long parGreyNonBlockStart = System.currentTimeMillis();
        var parGreyscaleNonBlock = new GreyScaleProcessor(threads)
                .processImage(myImage, ProcessorTaskType.NON_BLOCKING).getImage();
        long parGreyNonBlockTime = System.currentTimeMillis() - parGreyNonBlockStart;
        ImageIO.write(parGreyscaleNonBlock, "png", new File(baseName + "_greyscale_parallel_nonblocking.png"));
        System.out.println(parGreyNonBlockTime + " ms");

        System.out.println("   → Speedup (Blocking): " +
                String.format("%.2fx", (double)seqGreyTime/parGreyBlockTime));
        System.out.println("   → Speedup (Non-Blocking): " +
                String.format("%.2fx", (double)seqGreyTime/parGreyNonBlockTime));
        System.out.println();

        // ============= BRIGHTNESS ADJUSTMENT =============
        System.out.println("2. BRIGHTNESS ADJUSTMENT (" + brightnessMultiplier + "x brighter)");
        System.out.println("-------------------");

        // Sequential Brightness
        System.out.print("   Sequential... ");
        long seqBrightStart = System.currentTimeMillis();
        var seqBrightness = new SequentialBrightnessProcessor(brightnessMultiplier)
                .processImage(myImage).getImage();
        long seqBrightTime = System.currentTimeMillis() - seqBrightStart;
        ImageIO.write(seqBrightness, "png", new File(baseName + "_brightness_sequential.png"));
        System.out.println(seqBrightTime + " ms");

        // Parallel Brightness (Blocking)
        System.out.print("   Parallel (Blocking)... ");
        long parBrightBlockStart = System.currentTimeMillis();
        var parBrightnessBlock = new BrightnessProcessor(threads, brightnessMultiplier)
                .processImage(myImage, ProcessorTaskType.BLOCKING).getImage();
        long parBrightBlockTime = System.currentTimeMillis() - parBrightBlockStart;
        ImageIO.write(parBrightnessBlock, "png", new File(baseName + "_brightness_parallel_blocking.png"));
        System.out.println(parBrightBlockTime + " ms");

        // Parallel Brightness (Non-Blocking)
        System.out.print("   Parallel (Non-Blocking)... ");
        long parBrightNonBlockStart = System.currentTimeMillis();
        var parBrightnessNonBlock = new BrightnessProcessor(threads, brightnessMultiplier)
                .processImage(myImage, ProcessorTaskType.NON_BLOCKING).getImage();
        long parBrightNonBlockTime = System.currentTimeMillis() - parBrightNonBlockStart;
        ImageIO.write(parBrightnessNonBlock, "png", new File(baseName + "_brightness_parallel_nonblocking.png"));
        System.out.println(parBrightNonBlockTime + " ms");

        System.out.println("   → Speedup (Blocking): " +
                String.format("%.2fx", (double)seqBrightTime/parBrightBlockTime));
        System.out.println("   → Speedup (Non-Blocking): " +
                String.format("%.2fx", (double)seqBrightTime/parBrightNonBlockTime));
        System.out.println();

        // ============= HISTOGRAM GENERATION =============
        System.out.println("3. HISTOGRAM GENERATION");
        System.out.println("-------------------");

        // Sequential Histogram
        System.out.print("   Sequential... ");
        long seqHistStart = System.currentTimeMillis();
        var seqHistogram = new SequentialHistogramProcessor()
                .processImage(myImage).getHistogram();
        long seqHistTime = System.currentTimeMillis() - seqHistStart;
        seqHistogram.saveHistogram(new File(baseName + "_histogram_sequential.png"));
        System.out.println(seqHistTime + " ms");

        // Parallel Histogram (Blocking)
        System.out.print("   Parallel (Blocking)... ");
        long parHistBlockStart = System.currentTimeMillis();
        var parHistogramBlock = new HistogramProcessor(threads)
                .processImage(myImage, ProcessorTaskType.BLOCKING).getHistogram();
        long parHistBlockTime = System.currentTimeMillis() - parHistBlockStart;
        parHistogramBlock.saveHistogram(new File(baseName + "_histogram_parallel_blocking.png"));
        System.out.println(parHistBlockTime + " ms");

        // Parallel Histogram (Non-Blocking)
        System.out.print("   Parallel (Non-Blocking)... ");
        long parHistNonBlockStart = System.currentTimeMillis();
        var parHistogramNonBlock = new HistogramProcessor(threads)
                .processImage(myImage, ProcessorTaskType.NON_BLOCKING).getHistogram();
        long parHistNonBlockTime = System.currentTimeMillis() - parHistNonBlockStart;
        parHistogramNonBlock.saveHistogram(new File(baseName + "_histogram_parallel_nonblocking.png"));
        System.out.println(parHistNonBlockTime + " ms");

        System.out.println("   → Speedup (Blocking): " +
                String.format("%.2fx", (double)seqHistTime/parHistBlockTime));
        System.out.println("   → Speedup (Non-Blocking): " +
                String.format("%.2fx", (double)seqHistTime/parHistNonBlockTime));
        System.out.println();

        // ============= SUMMARY =============
        System.out.println("================================================");
        System.out.println("COMPREHENSIVE SUMMARY");
        System.out.println("================================================");

        System.out.println("\nGREYSCALE CONVERSION:");
        System.out.println("  Sequential:           " + seqGreyTime + " ms");
        System.out.println("  Parallel (Blocking):  " + parGreyBlockTime + " ms");
        System.out.println("  Parallel (NonBlock):  " + parGreyNonBlockTime + " ms");
        long bestGreyTime = Math.min(seqGreyTime, Math.min(parGreyBlockTime, parGreyNonBlockTime));
        System.out.println("  ★ Best: " + bestGreyTime + " ms (" +
                String.format("%.2fx speedup)", (double)seqGreyTime/bestGreyTime));

        System.out.println("\nBRIGHTNESS ADJUSTMENT:");
        System.out.println("  Sequential:           " + seqBrightTime + " ms");
        System.out.println("  Parallel (Blocking):  " + parBrightBlockTime + " ms");
        System.out.println("  Parallel (NonBlock):  " + parBrightNonBlockTime + " ms");
        long bestBrightTime = Math.min(seqBrightTime, Math.min(parBrightBlockTime, parBrightNonBlockTime));
        System.out.println("  ★ Best: " + bestBrightTime + " ms (" +
                String.format("%.2fx speedup)", (double)seqBrightTime/bestBrightTime));

        System.out.println("\nHISTOGRAM GENERATION:");
        System.out.println("  Sequential:           " + seqHistTime + " ms");
        System.out.println("  Parallel (Blocking):  " + parHistBlockTime + " ms");
        System.out.println("  Parallel (NonBlock):  " + parHistNonBlockTime + " ms");
        long bestHistTime = Math.min(seqHistTime, Math.min(parHistBlockTime, parHistNonBlockTime));
        System.out.println("  ★ Best: " + bestHistTime + " ms (" +
                String.format("%.2fx speedup)", (double)seqHistTime/bestHistTime));

        System.out.println("\n================================================");
        System.out.println("OVERALL BEST APPROACH:");

        // Calculate average speedup
        double avgSpeedupBlocking = ((double)seqGreyTime/parGreyBlockTime +
                (double)seqBrightTime/parBrightBlockTime +
                (double)seqHistTime/parHistBlockTime) / 3.0;
        double avgSpeedupNonBlocking = ((double)seqGreyTime/parGreyNonBlockTime +
                (double)seqBrightTime/parBrightNonBlockTime +
                (double)seqHistTime/parHistNonBlockTime) / 3.0;

        System.out.println("  Blocking avg speedup:     " + String.format("%.2fx", avgSpeedupBlocking));
        System.out.println("  Non-Blocking avg speedup: " + String.format("%.2fx", avgSpeedupNonBlocking));

        if (avgSpeedupNonBlocking > avgSpeedupBlocking) {
            System.out.println("  ★ Winner: Non-Blocking Parallel Processing");
        } else {
            System.out.println("  ★ Winner: Blocking Parallel Processing");
        }

        System.out.println("================================================");
        System.out.println("\n✓ Processing complete!");
        System.out.println("\nOutput files saved with prefix '" + baseName + "_'");
        System.out.println("Total files generated: 9 processed images + 3 histograms = 12 files");
    }
}