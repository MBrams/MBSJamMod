package com.mbrams.prisonworld.Handlers;

public class CameraReverseHandler {
    private static boolean cameraReverse = false;

    public static boolean isCameraReverse() {
        return cameraReverse;
    }

    public static void toggleCameraReverse() {
        cameraReverse = !cameraReverse;
    }
}
