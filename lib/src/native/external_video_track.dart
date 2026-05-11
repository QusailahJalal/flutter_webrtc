import 'dart:typed_data';

import 'package:webrtc_interface/webrtc_interface.dart';

import 'media_stream_track_impl.dart';
import 'utils.dart';

/// Creates a synthetic local video track backed by NV21 frames pushed from Dart
/// via [pushExternalNv21Frame] (Android only today).
Future<MediaStreamTrack> createExternalVideoTrack({String label = 'external_uvc'}) async {
  final response = await WebRTC.invokeMethod<Map<dynamic, dynamic>, dynamic>(
    'createExternalVideoTrack',
    <String, dynamic>{'label': label},
  );
  if (response == null) {
    throw Exception('createExternalVideoTrack returned null');
  }
  return MediaStreamTrackNative.fromMap(response, '');
}

Future<void> pushExternalNv21Frame({
  required String trackId,
  required Uint8List data,
  required int width,
  required int height,
  int? timestampNs,
}) async {
  await WebRTC.invokeMethod<void, void>(
    'externalVideoPushNv21',
    <String, dynamic>{
      'trackId': trackId,
      'data': data,
      'width': width,
      'height': height,
      'timestamp': timestampNs ?? DateTime.now().microsecondsSinceEpoch * 1000,
    },
  );
}
