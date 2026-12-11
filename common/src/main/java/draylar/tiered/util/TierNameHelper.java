package draylar.tiered.util;

import java.util.function.Supplier;

public class TierNameHelper {

    private static final ThreadLocal<Boolean> SKIP_TIER_NAME = ThreadLocal.withInitial(() -> false);

    public static boolean isSkippingTierName() {
        return SKIP_TIER_NAME.get();
    }

    public static <T> T withoutTierName(Supplier<T> supplier) {
        boolean previous = SKIP_TIER_NAME.get();
        SKIP_TIER_NAME.set(true);
        try {
            return supplier.get();
        } finally {
            SKIP_TIER_NAME.set(previous);
        }
    }

}
