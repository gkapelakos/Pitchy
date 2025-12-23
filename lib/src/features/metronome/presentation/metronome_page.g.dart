// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'metronome_page.dart';

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint, type=warning

@ProviderFor(MetronomeBpm)
const metronomeBpmProvider = MetronomeBpmProvider._();

final class MetronomeBpmProvider
    extends $NotifierProvider<MetronomeBpm, double> {
  const MetronomeBpmProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'metronomeBpmProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$metronomeBpmHash();

  @$internal
  @override
  MetronomeBpm create() => MetronomeBpm();

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(double value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<double>(value),
    );
  }
}

String _$metronomeBpmHash() => r'd64c2a23ea47950ed08d65c9cb43f1acccfde37a';

abstract class _$MetronomeBpm extends $Notifier<double> {
  double build();
  @$mustCallSuper
  @override
  void runBuild() {
    final created = build();
    final ref = this.ref as $Ref<double, double>;
    final element =
        ref.element
            as $ClassProviderElement<
              AnyNotifier<double, double>,
              double,
              Object?,
              Object?
            >;
    element.handleValue(ref, created);
  }
}

@ProviderFor(MetronomeRunning)
const metronomeRunningProvider = MetronomeRunningProvider._();

final class MetronomeRunningProvider
    extends $NotifierProvider<MetronomeRunning, bool> {
  const MetronomeRunningProvider._()
    : super(
        from: null,
        argument: null,
        retry: null,
        name: r'metronomeRunningProvider',
        isAutoDispose: true,
        dependencies: null,
        $allTransitiveDependencies: null,
      );

  @override
  String debugGetCreateSourceHash() => _$metronomeRunningHash();

  @$internal
  @override
  MetronomeRunning create() => MetronomeRunning();

  /// {@macro riverpod.override_with_value}
  Override overrideWithValue(bool value) {
    return $ProviderOverride(
      origin: this,
      providerOverride: $SyncValueProvider<bool>(value),
    );
  }
}

String _$metronomeRunningHash() => r'f14281651e150718624f186d887d588d00eb468d';

abstract class _$MetronomeRunning extends $Notifier<bool> {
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
