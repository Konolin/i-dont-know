#!/usr/bin/env bash
# Fails if the app could gain network access (ADR-0011, ADR-0014).
#   ./scripts/check-offline.sh               scan sources, manifests, Gradle files
#   ./scripts/check-offline.sh --classpath   also resolve the app's runtime classpath with Gradle, and check the merged
#                                            release manifest, also for components a library exports
# Merged manifests under */build/ are checked when they exist (CI runs this after assembleDebug).
set -uo pipefail
cd "$(dirname "$0")/.."

fail=0
report() { echo "::error::$1"; echo "  $2" | head -20; fail=1; }

# Group/artifact coordinates and imports that mean networking, analytics, crash reporting or ads.
FORBIDDEN_DEPS='io\.ktor|ktor-client|ktor-server|com\.squareup\.okhttp3|okhttp|com\.squareup\.retrofit2|retrofit|com\.google\.firebase|firebase-|com\.google\.(android\.)?gms|play-services|io\.sentry|com\.bugsnag|com\.crashlytics|com\.datadoghq|com\.amplitude|com\.mixpanel|com\.segment|io\.coil-kt\.coil3:coil-network|coil-network|com\.apollographql|io\.grpc|org\.java-websocket|com\.google\.android\.libraries\.places'
FORBIDDEN_IMPORTS='^\s*import\s+(io\.ktor|okhttp3|retrofit2|java\.net\.|javax\.net\.|android\.net\.http|com\.google\.firebase|com\.google\.android\.gms|platform\.Foundation\.NSURLSession|platform\.Foundation\.NSURLConnection|platform\.Network\.|coil3\.network)'
FORBIDDEN_PERMS='android\.permission\.(INTERNET|ACCESS_NETWORK_STATE|ACCESS_WIFI_STATE|CHANGE_NETWORK_STATE)'

exclude=(--exclude-dir=.git --exclude-dir=.gradle --exclude-dir=.idea --exclude-dir=.claude)

# 1. Manifests in source. A tag with tools:node="remove" takes a library's permission out, so it is ignored.
while IFS= read -r m; do
  if hits="$(tr '\n' ' ' < "$m" | sed -E 's/<!--[^>]*-->//g; s/<[^<>]*tools:node="remove"[^<>]*>//g' | grep -oE "$FORBIDDEN_PERMS")"; then
    report "Network permission declared in $m" "$hits"
  fi
done < <(find . -name AndroidManifest.xml -not -path '*/build/*' -not -path './.git/*' -not -path './.claude/*' 2>/dev/null)

# 2. Merged manifests (include permissions pulled in by libraries). The release one is what ships. It also goes
# through check-input-safety.sh, which otherwise reads only our own manifests: a library can add a component that other
# apps can open.
if [ "${1:-}" = "--classpath" ] && [ -x ./gradlew ]; then
  merged=androidApp/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml
  if ! out="$(./gradlew -q :androidApp:processReleaseMainManifest 2>&1)" || [ ! -f "$merged" ]; then
    report "No merged release manifest at $merged; did a new Android Gradle Plugin move it?" "$(tail -5 <<<"$out")"
  elif ! hits="$(./scripts/check-input-safety.sh "$merged")"; then
    report "Unsafe entry in the merged release manifest. If a library brings it, remove it in androidApp's manifest with tools:node=\"remove\"" "$hits"
  fi
fi
while IFS= read -r m; do
  if hits="$(grep -nE "$FORBIDDEN_PERMS" "$m")"; then report "Network permission in merged manifest $m" "$hits"; fi
done < <(find . -path '*/build/intermediates/merged_manifest*' -name AndroidManifest.xml 2>/dev/null)

# 3. Declared dependencies.
if hits="$(grep -rnE "$FORBIDDEN_DEPS" --include='*.toml' --include='*.gradle.kts' --include='*.gradle' "${exclude[@]}" --exclude-dir=build . 2>/dev/null \
  | grep -vE '^[^:]+:[0-9]+:[[:space:]]*(#|//|\*|exclude\()')"; then
  report "Forbidden networking/analytics dependency declared" "$hits"
fi

# 4. Imports in Kotlin/Java/Swift sources.
if hits="$(grep -rnE "$FORBIDDEN_IMPORTS" --include='*.kt' --include='*.java' "${exclude[@]}" --exclude-dir=build . 2>/dev/null)"; then
  report "Networking API imported" "$hits"
fi
# Usages that need no import of their own: fully qualified JVM classes, and Apple classes reached through
# a wildcard "import platform.Foundation.*". …WithContentsOfURL also loads web addresses, and geocoders and maps send
# coordinates to a server. iOS has no network permission, so this grep is the only gate there; read local files
# with NSFileHandle or NSInputStream. Comment lines are skipped.
FORBIDDEN_USES='\b(java\.net\.(URL|URI|HttpURLConnection|Socket|DatagramSocket|http\.)|javax\.net\.|NSURLSession|NSURLConnection|NSURLRequest|NSMutableURLRequest|nw_connection_|CFNetwork|(data|string|dictionary|array)WithContentsOfURL|CLGeocoder|platform\.MapKit|android\.location\.Geocoder|NSStream\.getStreamsToHost)'
if hits="$(grep -rnE "$FORBIDDEN_USES" --include='*.kt' --include='*.java' "${exclude[@]}" --exclude-dir=build . 2>/dev/null | grep -vE '^[^:]+:[0-9]+:[[:space:]]*(//|\*|/\*)')"; then
  report "Networking API used" "$hits"
fi
if hits="$(grep -rnE 'URLSession|NSURLConnection|import Network\b|contentsOf: *URL\(string|CLGeocoder|import MapKit' --include='*.swift' "${exclude[@]}" --exclude-dir=build . 2>/dev/null)"; then
  report "Networking API used in Swift" "$hits"
fi

# 5. Resolved runtime classpath (catches transitive dependencies).
if [ "${1:-}" = "--classpath" ] && [ -x ./gradlew ]; then
  # The release variant is what ships.
  if deps="$(./gradlew -q :androidApp:dependencies --configuration releaseRuntimeClasspath 2>&1)"; then
    if hits="$(grep -E "$FORBIDDEN_DEPS" <<<"$deps")"; then report "Forbidden library on the runtime classpath" "$hits"; fi
  else
    report "Could not resolve :androidApp releaseRuntimeClasspath" "$(tail -5 <<<"$deps")"
  fi
fi

if [ "$fail" -eq 0 ]; then echo "Offline check passed: no network permission, library or API found."; fi
exit "$fail"
