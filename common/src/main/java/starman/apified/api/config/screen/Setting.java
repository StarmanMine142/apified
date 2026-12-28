package starman.apified.api.config.screen;

@SuppressWarnings("unused")
public sealed class Setting<T> permits
        Setting.Bool,
        Setting.Int,
        Setting.Long,
        Setting.Float,
        Setting.Double {

    protected Setting() {}

    public static Bool ofBool(boolean value) { return new Bool(value); }
    public static Int ofInt(int value) { return new Int(value); }
    public static Long ofLong(long value) { return new Long(value); }
    public static Float ofFloat(float value) { return new Float(value); }
    public static Double ofDouble(double value) { return new Double(value); }

    public static final class Bool extends Setting<Boolean> {
        private boolean value;
        public Bool() { this(false); }
        public Bool(boolean value) { this.value = value; }
        public boolean get() { return value; }
        public void set(boolean value) { this.value = value; }
    }

    public static final class Int extends Setting<Integer> {
        private int value;
        public Int() { this(0); }
        public Int(int value) { this.value = value; }
        public int get() { return value; }
        public void set(int value) { this.value = value; }
    }

    public static final class Long extends Setting<java.lang.Long> {
        private long value;
        public Long() { this(0L); }
        public Long(long value) { this.value = value; }
        public long get() { return value; }
        public void set(long value) { this.value = value; }
    }

    public static final class Float extends Setting<java.lang.Float> {
        private float value;
        public Float() { this(0.0F); }
        public Float(float value) { this.value = value; }
        public float get() { return value; }
        public void set(float value) { this.value = value; }
    }

    public static final class Double extends Setting<java.lang.Double> {
        private double value;
        public Double() { this(0.0D); }
        public Double(double value) { this.value = value; }
        public double get() { return value; }
        public void set(double value) { this.value = value; }
    }
}