# NetBalance

Android app to monitor mobile data usage for all Bangladesh operators
(Grameenphone, Robi, Airtel, Banglalink, Teletalk).

## Status
- Phase 1: Project setup and dashboard (done)
- Phase 2: Live internet speed (next)

## Remaining data
No Bangladesh operator offers an official public API for remaining data
balance. The app therefore uses manual balance entry (checked via USSD)
minus usage measured with Android NetworkStatsManager / TrafficStats.
No fake balance is ever shown.

USSD balance codes:
- Grameenphone: *121*1*4#
- Robi: *8444*88#
- Airtel: *778*39#
- Banglalink: *5000*500#
- Teletalk: *152#

## Build
Push to GitHub; GitHub Actions builds a debug APK automatically
(see .github/workflows/build-apk.yml). Download it from the Actions tab.
