package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;


public enum Easing {
    LINEAR,
    IN_SINE, OUT_SINE, IN_OUT_SINE,
    IN_QUAD, OUT_QUAD, IN_OUT_QUAD,
    IN_CUBIC, OUT_CUBIC, IN_OUT_CUBIC,
    IN_QUART, OUT_QUART, IN_OUT_QUART,
    IN_QUINT, OUT_QUINT, IN_OUT_QUINT,
    IN_EXPO, OUT_EXPO, IN_OUT_EXPO,
    IN_CIRC, OUT_CIRC, IN_OUT_CIRC,
    IN_BACK, OUT_BACK, IN_OUT_BACK,
    IN_ELASTIC, OUT_ELASTIC, IN_OUT_ELASTIC,
    OUT_BOUNCE, IN_BOUNCE, IN_OUT_BOUNCE,
    SIGMOID;

    public double get(double t) {
        switch (this) {
            case LINEAR: return t;
            case IN_SINE: return 1 - Math.cos(t * Math.PI / 2);
            case OUT_SINE: return Math.sin(t * Math.PI / 2);
            case IN_OUT_SINE: return -(Math.cos(Math.PI * t) - 1) / 2;
            case IN_QUAD: return t * t;
            case OUT_QUAD: return 1 - (1 - t) * (1 - t);
            case IN_OUT_QUAD: return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
            case IN_CUBIC: return t * t * t;
            case OUT_CUBIC: return 1 - Math.pow(1 - t, 3);
            case IN_OUT_CUBIC: return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
            case IN_QUART: return t * t * t * t;
            case OUT_QUART: return 1 - Math.pow(1 - t, 4);
            case IN_OUT_QUART: return t < 0.5 ? 8 * t * t * t * t : 1 - Math.pow(-2 * t + 2, 4) / 2;
            case IN_QUINT: return t * t * t * t * t;
            case OUT_QUINT: return 1 - Math.pow(1 - t, 5);
            case IN_OUT_QUINT: return t < 0.5 ? 16 * t * t * t * t * t : 1 - Math.pow(-2 * t + 2, 5) / 2;
            case IN_EXPO: return t == 0 ? 0 : Math.pow(2, 10 * t - 10);
            case OUT_EXPO: return t == 1 ? 1 : 1 - Math.pow(2, -10 * t);
            case IN_OUT_EXPO: return t == 0 ? 0 : t == 1 ? 1 : t < 0.5 ? Math.pow(2, 20 * t - 10) / 2 : (2 - Math.pow(2, -20 * t + 10)) / 2;
            case IN_CIRC: return 1 - Math.sqrt(1 - Math.pow(t, 2));
            case OUT_CIRC: return Math.sqrt(1 - Math.pow(t - 1, 2));
            case IN_OUT_CIRC: return t < 0.5 ? (1 - Math.sqrt(1 - Math.pow(2 * t, 2))) / 2 : (Math.sqrt(1 - Math.pow(-2 * t + 2, 2)) + 1) / 2;
            case IN_BACK: {
                double c1 = 1.70158, c3 = c1 + 1;
                return c3 * t * t * t - c1 * t * t;
            }
            case OUT_BACK: {
                double c1 = 1.70158, c3 = c1 + 1;
                return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
            }
            case IN_OUT_BACK: {
                double c1 = 1.70158, c2 = c1 * 1.525;
                return t < 0.5
                        ? (Math.pow(2 * t, 2) * ((c2 + 1) * 2 * t - c2) / 2)
                        : (Math.pow(2 * t - 2, 2) * ((c2 + 1) * (t * 2 - 2) + c2) + 2) / 2;
            }
            case IN_ELASTIC: {
                if (t == 0) return 0; if (t == 1) return 1;
                double c4 = (2 * Math.PI) / 3;
                return -Math.pow(2, 10 * t - 10) * Math.sin((t * 10 - 10.75) * c4);
            }
            case OUT_ELASTIC: {
                if (t == 0) return 0; if (t == 1) return 1;
                double c4 = (2 * Math.PI) / 3;
                return Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * c4) + 1;
            }
            case IN_OUT_ELASTIC: {
                if (t == 0) return 0; if (t == 1) return 1;
                double c5 = (2 * Math.PI) / 4.5;
                double sin = Math.sin((20 * t - 11.125) * c5);
                return t < 0.5
                        ? -(Math.pow(2, 20 * t - 10) * sin) / 2
                        : (Math.pow(2, -20 * t + 10) * sin) / 2 + 1;
            }
            case OUT_BOUNCE: {
                if (t < 1 / 2.75) return 7.5625 * t * t;
                else if (t < 2 / 2.75) return 7.5625 * (t -= 1.5 / 2.75) * t + 0.75;
                else if (t < 2.5 / 2.75) return 7.5625 * (t -= 2.25 / 2.75) * t + 0.9375;
                else return 7.5625 * (t -= 2.625 / 2.75) * t + 0.984375;
            }
            case IN_BOUNCE: return 1 - OUT_BOUNCE.get(1 - t);
            case IN_OUT_BOUNCE: return t < 0.5
                    ? (1 - OUT_BOUNCE.get(1 - 2 * t)) / 2
                    : (1 + OUT_BOUNCE.get(2 * t - 1)) / 2;
            case SIGMOID: return 1 / (1 + Math.exp(-t));
            default: return t;
        }
    }
}
