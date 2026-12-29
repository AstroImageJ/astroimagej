package astroj;

import ij.ImagePlus;
import ij.process.FloatProcessor;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * A star on a sky that is an exact plane must be measured with its true flux when the background is fitted as a
 * plane, also when background star removal is enabled.
 */
class PhotometerPlaneBackgroundTest {
    private static final int SIZE = 200;
    private static final double XC = 120.3, YC = 90.6, FLUX = 50000.0, SIGMA = 2.0;
    private static final double SKY = 100.0, GX = 0.01, GY = 0.005;
    private static final double R_AP = 10.0, R_B1 = 15.0, R_B2 = 25.0;

    private static ImagePlus image() {
        var fp = new FloatProcessor(SIZE, SIZE);
        for (int j = 0; j < SIZE; j++) {
            for (int i = 0; i < SIZE; i++) {
                double dx = i + Centroid.PIXELCENTER - XC;
                double dy = j + Centroid.PIXELCENTER - YC;
                double star = FLUX / (2 * Math.PI * SIGMA * SIGMA) * Math.exp(-0.5 * (dx * dx + dy * dy) / (SIGMA * SIGMA));
                fp.setf(i, j, (float) (SKY + GX * dx + GY * dy + star));
            }
        }
        return new ImagePlus("plane sky", fp);
    }

    private static double measure(boolean removeBackStars, boolean exact, boolean parallel) {
        // Photometer.measure attaches an OverlayCanvas window (not shown) to the image, which needs a display
        assumeFalse(GraphicsEnvironment.isHeadless());
        boolean oldParallel = Photometer.USE_PARALLEL_PIXEL_PROCESS.get();
        var imp = image();
        try {
            Photometer.USE_PARALLEL_PIXEL_PROCESS.set(parallel);
            var photometer = new Photometer();
            photometer.setUsePlane(true);
            photometer.setRemoveBackStars(removeBackStars);
            photometer.measure(imp, exact, XC, YC, R_AP, R_B1, R_B2);
            assertEquals(SKY, photometer.backgroundBrightness(), 1e-3, "mean background in the aperture");
            return photometer.sourceBrightness();
        } finally {
            Photometer.USE_PARALLEL_PIXEL_PROCESS.set(oldParallel);
            if (imp.getWindow() != null) {
                imp.getWindow().dispose();
            }
        }
    }

    @Test
    void planeWithoutStarRemoval() {
        for (boolean exact : new boolean[]{true, false}) {
            for (boolean parallel : new boolean[]{true, false}) {
                assertEquals(FLUX, measure(false, exact, parallel), 0.5, "exact=" + exact + " parallel=" + parallel);
            }
        }
    }

    @Test
    void planeWithStarRemoval() {
        for (boolean exact : new boolean[]{true, false}) {
            for (boolean parallel : new boolean[]{true, false}) {
                assertEquals(FLUX, measure(true, exact, parallel), 0.5, "exact=" + exact + " parallel=" + parallel);
            }
        }
    }
}
