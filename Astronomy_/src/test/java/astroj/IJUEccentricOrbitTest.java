package astroj;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IJUEccentricOrbitTest {
    private static final double[] ECCENTRICITIES = {0.0, 0.087, 0.3, 0.517, 0.9};
    private static final double[] OMEGAS_DEG = {-135.0, -30.0, 0.0, 45.0, 90.0, 150.0, 270.0};

    /**
     * Independent reference: phase (mean anomaly / 2pi, in [0, 1)) of primary transit, measured from periastron.
     * The primary transit occurs at true anomaly f = pi/2 - omega.
     */
    private static double referenceTcPhase(double e, double omega) {
        double f = Math.PI / 2.0 - omega;
        double E = 2.0 * Math.atan2(Math.sqrt(1.0 - e) * Math.sin(f / 2.0), Math.sqrt(1.0 + e) * Math.cos(f / 2.0));
        double M = E - e * Math.sin(E); // Kepler's equation
        double phase = M / (2.0 * Math.PI);
        phase -= Math.floor(phase);
        return phase;
    }

    /** Difference of two phases on the unit circle, in (-0.5, 0.5]. */
    private static double phaseDifference(double a, double b) {
        double d = a - b;
        return d - Math.rint(d);
    }

    @Test
    void tcPhaseIsZeroWhenTransitIsAtPeriastron() {
        // omega = pi/2 puts the primary transit at true anomaly 0, i.e. at periastron
        for (double e : ECCENTRICITIES) {
            assertEquals(0.0, phaseDifference(IJU.getTcPhase(e, Math.PI / 2.0), 0.0), 1e-12, "e=" + e);
        }
    }

    @Test
    void tcPhaseSatisfiesKeplersEquation() {
        for (double e : ECCENTRICITIES) {
            for (double omegaDeg : OMEGAS_DEG) {
                double omega = Math.toRadians(omegaDeg);
                assertEquals(0.0, phaseDifference(IJU.getTcPhase(e, omega), referenceTcPhase(e, omega)), 1e-10,
                        "e=" + e + ", omega=" + omegaDeg + " deg");
            }
        }
    }

    @Test
    void eccentricTransitIsCenteredOnTc() {
        boolean useV2 = IJU.USE_TRANSIT_MODEL_V2.get();
        try {
            for (boolean v2 : new boolean[]{true, false}) {
                IJU.USE_TRANSIT_MODEL_V2.set(v2);
                for (double e : new double[]{0.3, 0.517}) {
                    for (double omegaDeg : new double[]{30.0, 120.0, 250.0}) {
                        assertTransitCenteredOnTc(e, Math.toRadians(omegaDeg),
                                "v2=" + v2 + ", e=" + e + ", omega=" + omegaDeg + " deg");
                    }
                }
            }
        } finally {
            IJU.USE_TRANSIT_MODEL_V2.set(useV2);
        }
    }

    private static void assertTransitCenteredOnTc(double e, double omega, String msg) {
        double P = 5.0, tc = 2460000.25, ar = 12.0, p0 = 0.1, u1 = 0.4, u2 = 0.2;
        double inclination = Math.PI / 2.0; // central transit: minimum flux exactly at conjunction
        int n = 2001;
        double halfWindow = 0.2; // days
        double[] t = new double[n];
        for (int i = 0; i < n; i++) {
            t[i] = tc - halfWindow + 2.0 * halfWindow * i / (n - 1);
        }
        double[] flux = IJU.transitModel(t, 1.0, inclination, p0, ar, tc, P, e, omega, u1, u2, false, 0.0, true);
        int iMin = 0;
        for (int i = 1; i < n; i++) {
            if (flux[i] < flux[iMin]) iMin = i;
        }
        assertTrue(flux[iMin] < 1.0 - 0.5 * p0 * p0, msg + ": no transit within +-" + halfWindow + " d of tc");
        double step = 2.0 * halfWindow / (n - 1);
        assertEquals(tc, t[iMin], 1.5 * step, msg + ": transit minimum is not at tc");
    }
}
