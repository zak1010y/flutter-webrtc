/*
 * CamBridge patch — not part of upstream flutter_webrtc.
 *
 * A copy of {@link Camera2Capturer} that accepts the {@link CameraEnumerator}
 * used to validate the camera id, instead of hardcoding a stock
 * {@link Camera2Enumerator}. That lets a probed (OEM-hidden) camera id pass
 * CameraCapturer's built-in validation. The capture session itself is created
 * exactly as Camera2Capturer does, via {@link Camera2Session}.
 */

package org.webrtc;

import android.content.Context;
import android.hardware.camera2.CameraManager;

/** {@link Camera2Capturer} that validates ids against a supplied enumerator. */
class ProbingCamera2Capturer extends CameraCapturer {

    private final Context context;
    private final CameraManager cameraManager;

    ProbingCamera2Capturer(
            Context context,
            String cameraName,
            CameraVideoCapturer.CameraEventsHandler eventsHandler,
            CameraEnumerator enumerator) {
        super(cameraName, eventsHandler, enumerator);
        this.context = context;
        this.cameraManager =
                (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
    }

    @Override
    protected void createCameraSession(
            CameraSession.CreateSessionCallback createSessionCallback,
            CameraSession.Events events,
            Context applicationContext,
            SurfaceTextureHelper surfaceTextureHelper,
            String cameraName,
            int width,
            int height,
            int framerate) {
        Camera2Session.create(
                createSessionCallback,
                events,
                applicationContext,
                cameraManager,
                surfaceTextureHelper,
                cameraName,
                width,
                height,
                framerate);
    }
}
