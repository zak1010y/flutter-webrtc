/*
 * CamBridge patch — not part of upstream flutter_webrtc.
 *
 * Some OEMs (measured on the Nothing Phone 3a Pro) omit the ultra-wide and
 * telephoto lenses from CameraManager.getCameraIdList(), so the stock
 * Camera2Enumerator never advertises them and they cannot be streamed — even
 * though CameraManager.openCamera() opens them fine when addressed by id (R-1).
 *
 * This enumerator additionally advertises any numeric camera id that answers
 * getCameraCharacteristics() but is missing from the standard list. Its
 * createCapturer() builds a capturer that validates the requested id against
 * THIS enumerator, so a probed (hidden) id is accepted rather than rejected by
 * CameraCapturer's built-in check against the stock list.
 */

package org.webrtc;

import android.content.Context;
import android.hardware.camera2.CameraManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A {@link Camera2Enumerator} that also surfaces OEM-hidden camera ids. */
public class ProbingCamera2Enumerator extends Camera2Enumerator {

    /** How many numeric camera ids to probe beyond the advertised list. */
    private static final int MAX_PROBED_ID = 10;

    private final Context context;

    public ProbingCamera2Enumerator(Context context) {
        super(context);
        this.context = context;
    }

    @Override
    public String[] getDeviceNames() {
        final CameraManager cameraManager =
                (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);

        final List<String> names = new ArrayList<>();
        if (cameraManager == null) {
            return names.toArray(new String[0]);
        }

        try {
            names.addAll(Arrays.asList(cameraManager.getCameraIdList()));
        } catch (Exception e) {
            Logging.e("ProbingCamera2Enumerator", "getCameraIdList failed", e);
        }

        // Add any low-numbered id that has characteristics but is hidden from
        // the list — the ultra-wide/telephoto the OEM declined to advertise.
        for (int i = 0; i < MAX_PROBED_ID; i++) {
            final String id = Integer.toString(i);
            if (names.contains(id)) {
                continue;
            }
            try {
                cameraManager.getCameraCharacteristics(id);
                names.add(id);
            } catch (Exception ignored) {
                // Not a real camera id; skip it.
            }
        }

        return names.toArray(new String[0]);
    }

    @Override
    public CameraVideoCapturer createCapturer(
            String cameraName, CameraVideoCapturer.CameraEventsHandler eventsHandler) {
        // Validate against THIS enumerator (which knows the probed ids), so a
        // hidden id is not rejected by the stock list-based check.
        return new ProbingCamera2Capturer(context, cameraName, eventsHandler, this);
    }
}
