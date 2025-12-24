package silly.homak.tritium;

import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.util.function.DoubleUnaryOperator;

/**
 * Comprehensive interpolation utilities for smooth animations and transitions.
 * All interpolation functions expect t in range [0, 1].
 */
public class Easing {

    /**
     * Linear interpolation between two double values.
     */
    public static double lerp(double start, double end, double t) {
        t = clamp(t);
        return start + (end - start) * t;
    }

    /**
     * Linear interpolation between two float values.
     */
    public static float lerp(float start, float end, float t) {
        t = clamp(t);
        return start + (end - start) * t;
    }

    /**
     * Linear interpolation between two integer values.
     */
    public static int lerp(int start, int end, float t) {
        t = clamp(t);
        return start + Math.round((end - start) * t);
    }

    /**
     * Linear interpolation between two long values.
     */
    public static long lerp(long start, long end, float t) {
        t = clamp(t);
        return start + Math.round((end - start) * t);
    }

    /**
     * Linear interpolation between two Vec3d vectors.
     */
    public static Vec3d lerp(Vec3d start, Vec3d end, double t) {
        t = clamp(t);
        double x = start.x + (end.x - start.x) * t;
        double y = start.y + (end.y - start.y) * t;
        double z = start.z + (end.z - start.z) * t;
        return new Vec3d(x, y, z);
    }

    /**
     * Linear interpolation between two Vec3d vectors.
     */
    public static Vec3d lerp(Vec3d start, Vec3d end, float t) {
        t = clamp(t);
        double x = start.getX() + (end.getX() - start.getX()) * t;
        double y = start.getY() + (end.getY() - start.getY()) * t;
        double z = start.getZ() + (end.getZ() - start.getZ()) * t;
        return new Vec3d(x, y, z);
    }

    /**
     * Spherical linear interpolation (SLERP) for quaternions.
     * Useful for smooth rotation interpolation.
     */
    public static Quaternionf slerp(Quaternionf start, Quaternionf end, float t) {
        t = clamp(t);
        Quaternionf result = new Quaternionf();
        start.slerp(end, t, result);
        return result;
    }

    // QUADRATIC EASING
    public static double easeInQuad(double t) {
        t = clamp(t);
        return t * t;
    }

    public static double easeOutQuad(double t) {
        t = clamp(t);
        return t * (2 - t);
    }

    public static double easeInOutQuad(double t) {
        t = clamp(t);
        return t < 0.5 ? 2 * t * t : -1 + (4 - 2 * t) * t;
    }

    // CUBIC EASING
    public static double easeInCubic(double t) {
        t = clamp(t);
        return t * t * t;
    }

    public static double easeOutCubic(double t) {
        t = clamp(t);
        t -= 1;
        return t * t * t + 1;
    }

    public static double easeInOutCubic(double t) {
        t = clamp(t);
        return t < 0.5 ? 4 * t * t * t : (t - 1) * (2 * t - 2) * (2 * t - 2) + 1;
    }

    // QUARTIC EASING
    public static double easeInQuart(double t) {
        t = clamp(t);
        return t * t * t * t;
    }

    public static double easeOutQuart(double t) {
        t = clamp(t);
        t -= 1;
        return 1 - t * t * t * t;
    }

    public static double easeInOutQuart(double t) {
        t = clamp(t);
        return t < 0.5 ? 8 * t * t * t * t : 1 - 8 * (--t) * t * t * t;
    }

    // QUINTIC EASING
    public static double easeInQuint(double t) {
        t = clamp(t);
        return t * t * t * t * t;
    }

    public static double easeOutQuint(double t) {
        t = clamp(t);
        t -= 1;
        return t * t * t * t * t + 1;
    }

    public static double easeInOutQuint(double t) {
        t = clamp(t);
        return t < 0.5 ? 16 * t * t * t * t * t : 1 + 16 * (--t) * t * t * t * t;
    }

    // SINUSOIDAL EASING
    public static double easeInSine(double t) {
        t = clamp(t);
        return 1 - Math.cos((t * Math.PI) / 2);
    }

    public static double easeOutSine(double t) {
        t = clamp(t);
        return Math.sin((t * Math.PI) / 2);
    }

    public static double easeInOutSine(double t) {
        t = clamp(t);
        return -(Math.cos(Math.PI * t) - 1) / 2;
    }

    // EXPONENTIAL EASING
    public static double easeInExpo(double t) {
        t = clamp(t);
        return t == 0 ? 0 : Math.pow(2, 10 * t - 10);
    }

    public static double easeOutExpo(double t) {
        t = clamp(t);
        return t == 1 ? 1 : 1 - Math.pow(2, -10 * t);
    }

    public static double easeInOutExpo(double t) {
        t = clamp(t);
        if (t == 0) return 0;
        if (t == 1) return 1;
        if (t < 0.5) return Math.pow(2, 20 * t - 10) / 2;
        return (2 - Math.pow(2, -20 * t + 10)) / 2;
    }

    // CIRCULAR EASING
    public static double easeInCirc(double t) {
        t = clamp(t);
        return 1 - Math.sqrt(1 - t * t);
    }

    public static double easeOutCirc(double t) {
        t = clamp(t);
        t -= 1;
        return Math.sqrt(1 - t * t);
    }

    public static double easeInOutCirc(double t) {
        t = clamp(t);
        return t < 0.5
                ? (1 - Math.sqrt(1 - 4 * t * t)) / 2
                : (Math.sqrt(1 - (-2 * t + 2) * (-2 * t + 2)) + 1) / 2;
    }

    // ELASTIC EASING
    public static double easeInElastic(double t) {
        t = clamp(t);
        if (t == 0) return 0;
        if (t == 1) return 1;
        return -Math.pow(2, 10 * t - 10) * Math.sin((t * 10 - 10.75) * ((2 * Math.PI) / 3));
    }

    public static double easeOutElastic(double t) {
        t = clamp(t);
        if (t == 0) return 0;
        if (t == 1) return 1;
        return Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * ((2 * Math.PI) / 3)) + 1;
    }

    public static double easeInOutElastic(double t) {
        t = clamp(t);
        if (t == 0) return 0;
        if (t == 1) return 1;
        if (t < 0.5) {
            return -(Math.pow(2, 20 * t - 10) * Math.sin((20 * t - 11.125) * ((2 * Math.PI) / 4.5))) / 2;
        }
        return Math.pow(2, -20 * t + 10) * Math.sin((20 * t - 11.125) * ((2 * Math.PI) / 4.5)) / 2 + 1;
    }

    // BOUNCE EASING
    public static double easeInBounce(double t) {
        t = clamp(t);
        return 1 - easeOutBounce(1 - t);
    }

    public static double easeOutBounce(double t) {
        t = clamp(t);
        if (t < 1 / 2.75) {
            return 7.5625 * t * t;
        } else if (t < 2 / 2.75) {
            t -= 1.5 / 2.75;
            return 7.5625 * t * t + 0.75;
        } else if (t < 2.5 / 2.75) {
            t -= 2.25 / 2.75;
            return 7.5625 * t * t + 0.9375;
        } else {
            t -= 2.625 / 2.75;
            return 7.5625 * t * t + 0.984375;
        }
    }

    public static double easeInOutBounce(double t) {
        t = clamp(t);
        return t < 0.5
                ? (1 - easeOutBounce(1 - 2 * t)) / 2
                : (1 + easeOutBounce(2 * t - 1)) / 2;
    }

    // BACK EASING
    public static double easeInBack(double t) {
        t = clamp(t);
        final double c1 = 1.70158;
        final double c3 = c1 + 1;
        return c3 * t * t * t - c1 * t * t;
    }

    public static double easeOutBack(double t) {
        t = clamp(t);
        final double c1 = 1.70158;
        final double c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    }

    public static double easeInOutBack(double t) {
        t = clamp(t);
        final double c1 = 1.70158;
        final double c2 = c1 * 1.525;

        return t < 0.5
                ? (Math.pow(2 * t, 2) * ((c2 + 1) * 2 * t - c2)) / 2
                : (Math.pow(2 * t - 2, 2) * ((c2 + 1) * (t * 2 - 2) + c2) + 2) / 2;
    }

    /**
     * Smoothstep interpolation (3rd order).
     * Results in a smooth acceleration and deceleration.
     */
    public static double smoothstep(double edge0, double edge1, double x) {
        x = clamp((x - edge0) / (edge1 - edge0));
        return x * x * (3 - 2 * x);
    }

    /**
     * Smootherstep interpolation (5th order).
     * Even smoother acceleration/deceleration with zero 1st and 2nd derivatives at edges.
     */
    public static double smootherstep(double edge0, double edge1, double x) {
        x = clamp((x - edge0) / (edge1 - edge0));
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    /**
     * Smootheststep interpolation (7th order).
     * Zero 1st, 2nd, and 3rd derivatives at edges.
     */
    public static double smootheststep(double edge0, double edge1, double x) {
        x = clamp((x - edge0) / (edge1 - edge0));
        return -20 * Math.pow(x, 7) + 70 * Math.pow(x, 6) - 84 * Math.pow(x, 5) + 35 * Math.pow(x, 4);
    }

    /**
     * Linear interpolation between two ARGB colors.
     */
    public static int lerpColor(int color1, int color2, float t) {
        t = clamp(t);

        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        int a = (int) lerp(a1, a2, t);
        int r = (int) lerp(r1, r2, t);
        int g = (int) lerp(g1, g2, t);
        int b = (int) lerp(b1, b2, t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Interpolate between two RGB colors as Vec3d
     */
    public static Vec3d lerpRGB(Vec3d rgb1, Vec3d rgb2, float t) {
        t = clamp(t);
        double r = lerp(rgb1.getX(), rgb2.getX(), t);
        double g = lerp(rgb1.getY(), rgb2.getY(), t);
        double b = lerp(rgb1.getZ(), rgb2.getZ(), t);
        return new Vec3d(r, g, b);
    }

    /**
     * Interpolate between two HSV colors.
     * Handles hue wrapping around 360 degrees.
     */
    public static Vec3d lerpHSV(Vec3d hsv1, Vec3d hsv2, float t) {
        t = clamp(t);

        double h1 = hsv1.getX();
        double s1 = hsv1.getY();
        double v1 = hsv1.getZ();

        double h2 = hsv2.getX();
        double s2 = hsv2.getY();
        double v2 = hsv2.getZ();

        double dh = h2 - h1;
        if (dh > 180) dh -= 360;
        else if (dh < -180) dh += 360;

        double h = h1 + dh * t;
        if (h < 0) h += 360;
        else if (h >= 360) h -= 360;

        double s = lerp(s1, s2, t);
        double v = lerp(v1, v2, t);

        return new Vec3d(h, s, v);
    }

    /**
     * Interpolate through a gradient of colors.
     * @param colors Array of colors to interpolate through
     * @param t Progress through gradient (0 to 1)
     * @return Interpolated color
     */
    public static int gradientColor(int[] colors, double t) {
        t = clamp(t);

        if (colors.length == 0) return 0;
        if (colors.length == 1) return colors[0];

        double segment = 1.0 / (colors.length - 1);
        int segmentIndex = (int) (t / segment);

        if (segmentIndex >= colors.length - 1) {
            return colors[colors.length - 1];
        }

        double segmentT = (t - segmentIndex * segment) / segment;
        return lerpColor(colors[segmentIndex], colors[segmentIndex + 1], (float) segmentT);
    }

    /**
     * Catmull-Rom spline interpolation between four points.
     * @param p0 First control point
     * @param p1 Second control point (start)
     * @param p2 Third control point (end)
     * @param p3 Fourth control point
     * @param t Interpolation parameter (0 at p1, 1 at p2)
     */
    public static double catmullRom(double p0, double p1, double p2, double p3, double t) {
        t = clamp(t);
        return 0.5 * ((2 * p1) +
                (-p0 + p2) * t +
                (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t +
                (-p0 + 3 * p1 - 3 * p2 + p3) * t * t * t);
    }

    /**
     * Hermite interpolation between two points with specified tangents.
     */
    public static double hermite(double p0, double m0, double p1, double m1, double t) {
        t = clamp(t);
        double t2 = t * t;
        double t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * p0 +
                (t3 - 2 * t2 + t) * m0 +
                (-2 * t3 + 3 * t2) * p1 +
                (t3 - t2) * m1;
    }

    /**
     * Ping-pong interpolation between 0 and 1.
     * @param t Time parameter (can be outside [0,1])
     * @return Value that oscillates between 0 and 1
     */
    public static double pingPong(double t) {
        t = t - Math.floor(t / 2) * 2;
        return t < 1 ? t : 2 - t;
    }

    /**
     * Sine wave oscillation between min and max values.
     */
    public static double oscillate(double time, double period, double min, double max) {
        double amplitude = (max - min) / 2;
        double midpoint = (max + min) / 2;
        return midpoint + amplitude * Math.sin(2 * Math.PI * time / period);
    }

    /**
     * Triangle wave oscillation between min and max values.
     */
    public static double triangleWave(double time, double period, double min, double max) {
        double position = (time % period) / period;
        double value = position < 0.5 ? position * 2 : 2 - position * 2;
        return lerp(min, max, value);
    }

    /**
     * Sawtooth wave from min to max.
     */
    public static double sawtoothWave(double time, double period, double min, double max) {
        double position = (time % period) / period;
        return lerp(min, max, position);
    }

    /**
     * Clamp a value between 0 and 1.
     */
    public static double clamp(double t) {
        return Math.max(0, Math.min(1, t));
    }

    /**
     * Clamp a value between 0 and 1.
     */
    public static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }

    /**
     * Normalize a value from one range to another.
     */
    public static double normalize(double value, double min, double max) {
        return (value - min) / (max - min);
    }

    /**
     * Remap a value from one range to another.
     */
    public static double remap(double value, double oldMin, double oldMax, double newMin, double newMax) {
        double normalized = normalize(value, oldMin, oldMax);
        return lerp(newMin, newMax, normalized);
    }

    /**
     * Eased interpolation with custom easing function.
     */
    public static double easedLerp(double start, double end, double t, DoubleUnaryOperator easing) {
        t = clamp(t);
        double easedT = easing.applyAsDouble(t);
        return lerp(start, end, easedT);
    }

    /**
     * Eased interpolation with enum easing function.
     */
    public static double easedLerp(double start, double end, double t, EasingType easing) {
        return easedLerp(start, end, t, easing.getFunction());
    }

    /**
     * Type of easing function to use.
     */
    public enum EasingType {
        LINEAR(t -> t),
        QUAD_IN(Easing::easeInQuad),
        QUAD_OUT(Easing::easeOutQuad),
        QUAD_IN_OUT(Easing::easeInOutQuad),
        CUBIC_IN(Easing::easeInCubic),
        CUBIC_OUT(Easing::easeOutCubic),
        CUBIC_IN_OUT(Easing::easeInOutCubic),
        SINE_IN(Easing::easeInSine),
        SINE_OUT(Easing::easeOutSine),
        SINE_IN_OUT(Easing::easeInOutSine),
        EXPO_IN(Easing::easeInExpo),
        EXPO_OUT(Easing::easeOutExpo),
        EXPO_IN_OUT(Easing::easeInOutExpo),
        CIRC_IN(Easing::easeInCirc),
        CIRC_OUT(Easing::easeOutCirc),
        CIRC_IN_OUT(Easing::easeInOutCirc),
        ELASTIC_IN(Easing::easeInElastic),
        ELASTIC_OUT(Easing::easeOutElastic),
        ELASTIC_IN_OUT(Easing::easeInOutElastic),
        BOUNCE_IN(Easing::easeInBounce),
        BOUNCE_OUT(Easing::easeOutBounce),
        BOUNCE_IN_OUT(Easing::easeInOutBounce),
        BACK_IN(Easing::easeInBack),
        BACK_OUT(Easing::easeOutBack),
        BACK_IN_OUT(Easing::easeInOutBack);

        private final DoubleUnaryOperator function;

        EasingType(DoubleUnaryOperator function) {
            this.function = function;
        }

        public DoubleUnaryOperator getFunction() {
            return function;
        }

        public double apply(double t) {
            return function.applyAsDouble(t);
        }
    }

    /**
     * Interpolator interface for custom interpolation types.
     */
    @FunctionalInterface
    public interface Interpolator {
        double interpolate(double start, double end, double t);
    }

    /**
     * Builder for creating complex interpolation sequences.
     */
    public static class EasingBuilder {
        private double startValue;
        private double endValue;
        private EasingType easing = EasingType.LINEAR;
        private double duration = 1.0;
        private double delay = 0.0;

        public static EasingBuilder create() {
            return new EasingBuilder();
        }

        public EasingBuilder from(double start) {
            this.startValue = start;
            return this;
        }

        public EasingBuilder to(double end) {
            this.endValue = end;
            return this;
        }

        public EasingBuilder withEasing(EasingType easing) {
            this.easing = easing;
            return this;
        }

        public EasingBuilder over(double duration) {
            this.duration = duration;
            return this;
        }

        public EasingBuilder withDelay(double delay) {
            this.delay = delay;
            return this;
        }

        /**
         * Calculate interpolated value at given time.
         * @param time Current time (should start at 0)
         * @return Interpolated value
         */
        public double at(double time) {
            if (time < delay) {
                return startValue;
            }

            double elapsed = Math.min(time - delay, duration);
            double t = elapsed / duration;
            double easedT = easing.apply(t);

            return lerp(startValue, endValue, easedT);
        }

        /**
         * Check if interpolation is complete at given time.
         */
        public boolean isComplete(double time) {
            return time >= delay + duration;
        }
    }
    /**
     * Example: Smooth camera movement between two points.
     */
    public static Vec3d smoothCameraMovement(Vec3d startPos, Vec3d endPos, double elapsedTime, double totalTime) {
        double progress = elapsedTime / totalTime;
        double easedProgress = easeInOutCubic(progress);
        return lerp(startPos, endPos, easedProgress);
    }

    /**
     * Example: Pulsing glow effect.
     */
    public static float pulse(float time, float speed, float min, float max) {
        float pulseValue = (float) oscillate(time, speed, min, max);
        return pulseValue;
    }

    /**
     * Example: Color transition for UI elements.
     */
    public static int uiColorTransition(int normalColor, int hoverColor, float hoverProgress) {
        return lerpColor(normalColor, hoverColor, (float) easeOutQuad(hoverProgress));
    }
}