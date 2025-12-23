// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'tuner_page.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(TunerRunning)
const tunerRunningProvider = TunerRunningProvider._();

final class TunerRunningProvider extends $NotifierProvider<TunerRunning, bool> {
  const TunerRunningProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'tunerRunningProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$tunerRunningHash();

  @$internal
  @override
  TunerRunning create() => TunerRunning();

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(bool value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<bool>(value),
    );
  }
}

String _$tunerRunningHash() => r'35bbfc015dcfe465d16d445dba2e0655b26744cf';

abstract class _$TunerRunning extends $Notifier<bool> {
  bool build();
  @$mustCallSuper
  @override
  void runBuild() {
    final created = build();
    final ref = this.ref as $Ref<bool, bool>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<bool, bool>,
              bool,
              Object?,
              Object?
            >;
    element.handleValue(ref, created);
  }
}
