package starman.apified;

import java.util.Objects;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public final class PlatformEnv {
    private static BooleanSupplier clientCheck = () -> true;
    private static BooleanSupplier devCheck = () -> false;
    private static boolean clientSet;
    private static boolean devSet;

    private PlatformEnv() {}

    public static void setClientCheck(BooleanSupplier supplier) {
        if (clientSet) {
            throw new IllegalStateException("Client environment check already set");
        }
        clientCheck = Objects.requireNonNull(supplier, "supplier");
        clientSet = true;
    }

    public static void setDevCheck(BooleanSupplier supplier) {
        if (devSet) {
            throw new IllegalStateException("Dev environment check already set");
        }
        devCheck = Objects.requireNonNull(supplier, "supplier");
        devSet = true;
    }

    public static boolean isClient() {
        return clientCheck.getAsBoolean();
    }

    public static boolean isDevelopmentEnvironment() {
        return devCheck.getAsBoolean();
    }
}