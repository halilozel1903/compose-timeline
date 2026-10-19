#!/usr/bin/env bash
# Captures README screenshots of the sample app on a running emulator.
# The sample shows bundled demo content only (a demo order, the changelog of a made-up app and a demo signup form),
# so nothing is loaded from the network. It opens each screen from the `scene` extra and logs SCENE_READY once the
# screen has settled; scenes turn the pulse animation off (active items show a still halo) so the UI goes idle for
# the UI dump. A scene that logs SCENE_FAILED or never becomes ready fails the run. Every capture is also checked for
# the expected text and for a blank image.
#
#   bash scripts/screenshots.sh tablet   # pixel_tablet in landscape: the alternating changelog
#   bash scripts/screenshots.sh phone    # pixel_7: order tracking, changelog and signup stepper, plus order in dark
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

device="${1:-phone}"

# The text each scene must show; the capture fails without it.
expected_text() {
  case "$1" in
    order) echo "Shipment updates" ;;
    history) echo "Changelog" ;;
    stepper) echo "Pick a few topics for your feed" ;;
    tablet-history) echo "Widgets and quick actions" ;;
  esac
}

install_sample
set_night_mode light
if [ "$device" = tablet ]; then
  ensure_landscape
  fresh_launch --es scene tablet-history
  wait_for_scene tablet-history
  capture "tablet-history" "$(expected_text tablet-history)"
else
  for scene in order history stepper; do
    fresh_launch --es scene "$scene"
    wait_for_scene "$scene"
    capture "phone-$scene" "$(expected_text "$scene")"
  done
  set_night_mode dark
  fresh_launch --es scene order
  wait_for_scene order
  capture "phone-order-dark" "$(expected_text order)"
  set_night_mode light
fi
