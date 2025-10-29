package com.mbrams.prisonworld.Handlers;

public class CameraShakeHandler {
    private static float shakeAmount = 0f;
    private static float shakeDuration = 0f;
    private static long lastShakeTime = 0;

    public static void applyShake(float amount, float duration) {
        shakeAmount = amount;
        shakeDuration = duration;
        lastShakeTime = System.currentTimeMillis();
    }

    public static boolean isShaking() {
        return shakeDuration > 0;
    }

    public static float getShakeOffset() {
        if (shakeDuration <= 0) return 0f;

        long currentTime = System.currentTimeMillis();
        float elapsed = (currentTime - lastShakeTime) / 1000f;

        if (elapsed >= shakeDuration) {
            shakeDuration = 0;
            shakeAmount = 0;
            return 0f;
        }

        float progress = elapsed / shakeDuration;
        float currentShake = shakeAmount * (1f - progress);

        return (float) (Math.random() * 2 - 1) * currentShake;
    }
}