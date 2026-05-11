package com.cloudwebrtc.webrtc;

import android.util.Log;

import org.webrtc.CapturerObserver;
import org.webrtc.NV21Buffer;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.VideoFrame;
import org.webrtc.VideoTrack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Feeds NV21 preview frames into a synthetic {@link org.webrtc.VideoSource} for tracks created
 * via {@code createExternalVideoTrack}.
 */
public final class ExternalVideoTrackManager {
    private static final String TAG = "ExternalVideoTrack";
    private static final ConcurrentHashMap<String, CapturerObserver> observers = new ConcurrentHashMap<>();

    private ExternalVideoTrackManager() {}

    public static Map<String, Object> createTrack(
            PeerConnectionFactory factory,
            String label,
            Map<String, LocalTrack> localTracks) {
        if (factory == null) {
            throw new IllegalStateException("PeerConnectionFactory is null");
        }
        String trackId = UUID.randomUUID().toString();
        org.webrtc.VideoSource source = factory.createVideoSource(false);
        VideoTrack videoTrack = factory.createVideoTrack(trackId, source);
        observers.put(trackId, source.getCapturerObserver());
        synchronized (localTracks) {
            localTracks.put(trackId, new com.cloudwebrtc.webrtc.video.LocalVideoTrack(videoTrack));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", trackId);
        map.put("label", label != null ? label : trackId);
        map.put("kind", "video");
        map.put("enabled", true);
        map.put("remote", false);
        Map<String, Object> settings = new HashMap<>();
        settings.put("deviceId", "external_uvc");
        settings.put("kind", "videoinput");
        map.put("settings", settings);
        return map;
    }

    public static void pushNv21(String trackId, byte[] nv21, int width, int height, long timestampNs) {
        CapturerObserver obs = observers.get(trackId);
        if (obs == null) {
            return;
        }
        if (nv21 == null || width <= 0 || height <= 0) {
            return;
        }
        try {
            byte[] copy = java.util.Arrays.copyOf(nv21, nv21.length);
            NV21Buffer buffer = new NV21Buffer(copy, width, height, null);
            VideoFrame frame = new VideoFrame(buffer, 0, timestampNs);
            obs.onFrameCaptured(frame);
            frame.release();
        } catch (Throwable t) {
            Log.e(TAG, "pushNv21 failed", t);
        }
    }

    public static void clearObserver(String trackId) {
        observers.remove(trackId);
    }
}
