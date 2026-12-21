package com.vanillatweaks.trim;
public final class TrimPotionContext {
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);
    public static void enter() { DEPTH.set(DEPTH.get() + 1); }
    public static void exit() { DEPTH.set(Math.max(0, DEPTH.get() - 1)); }
    public static boolean active() { return DEPTH.get() > 0; }
    private TrimPotionContext() {}
}
