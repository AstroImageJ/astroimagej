package Astronomy.multiplot.modelling;

import Astronomy.MultiPlot_;
import astroj.IJU;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * MultiPlot_.omega holds the argument of periastron in degrees (as entered in the UI), while IJU.transitModel
 * expects radians.
 */
class FitLightCurveChi2OmegaTest {
    private static final int CURVE = 0;
    private static final double P = 5.0, TC = 2460000.25, AR = 12.0, P0 = 0.1, U1 = 0.4, U2 = 0.2;

    private static void setOrbit(double e, double omegaDeg, boolean lockAr) {
        MultiPlot_.forceCircularOrbit = new boolean[]{false};
        MultiPlot_.eccentricity = new double[]{e};
        MultiPlot_.omega = new double[]{omegaDeg};
        MultiPlot_.orbitalPeriod = new double[]{P};
        MultiPlot_.useLonAscNode = new boolean[]{false};
        MultiPlot_.lonAscNode = new double[]{0.0};
        MultiPlot_.useTransitFit = new boolean[]{true};
        MultiPlot_.bpLock = new boolean[]{false};
        boolean[] locks = new boolean[7];
        Arrays.fill(locks, true);
        locks[2] = lockAr;
        MultiPlot_.lockToCenter = new boolean[][]{locks};
        MultiPlot_.usePriorWidth = new boolean[][]{new boolean[7]};
        MultiPlot_.priorWidth = new double[][]{new double[7]};
        MultiPlot_.autoUpdatePrior = new boolean[][]{new boolean[7]};
    }

    private static double chi2(double[] t, double[] y, double inclinationDeg, double[] params) {
        double[] yErr = new double[t.length];
        Arrays.fill(yErr, 1e-4);
        double[] priorCenter = {1.0, P0 * P0, AR, TC, inclinationDeg, U1, U2};
        var fcn = new FitLightCurveChi2(CURVE, t[0], t[t.length - 1], false, y, 1.0, 0.0, t, yErr,
                new boolean[7], 0.0, priorCenter, new int[0], 7, new double[0][], new int[]{2});
        return fcn.function(params);
    }

    private static double[] times() {
        double[] t = new double[401];
        for (int i = 0; i < t.length; i++) {
            t[i] = TC - 0.2 + 0.4 * i / (t.length - 1);
        }
        return t;
    }

    @Test
    void modelUsesOmegaInDegrees() {
        double e = 0.3, omegaDeg = 60.0, inclinationDeg = 89.0;
        setOrbit(e, omegaDeg, true);
        double[] t = times();
        // synthetic data from the transit model with omega in radians
        double[] y = IJU.transitModel(t, 1.0, Math.toRadians(inclinationDeg), P0, AR, TC, P, e,
                Math.toRadians(omegaDeg), U1, U2, false, 0.0, true);
        assertEquals(0.0, chi2(t, y, inclinationDeg, new double[]{0.0}), 1e-6);
    }

    @Test
    void impactParameterBoundaryUsesOmegaInDegrees() {
        // a cos(i) = 0.8 and e = 0.5, omega = -90 deg: b = 0.8 (1 - e^2) / (1 + e sin(omega)) = 1.2 > 1 + p,
        // so the planet does not transit and the trial must be rejected.
        double e = 0.5, omegaDeg = -90.0;
        double inclinationDeg = Math.toDegrees(Math.acos(0.8 / AR));
        setOrbit(e, omegaDeg, false);
        double[] t = times();
        double[] y = new double[t.length];
        Arrays.fill(y, 1.0);
        assertEquals(Double.POSITIVE_INFINITY, chi2(t, y, inclinationDeg, new double[]{AR}));
    }
}
