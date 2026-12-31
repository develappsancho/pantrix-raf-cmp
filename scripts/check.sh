#!/bin/zsh
# Everything a change has to pass. With --read-only, what needs no build of the app: the words, the files Raf's three
# projects share, the format and detekt.
set -u
cd "${0:h}/.."
failed=0

step() {
    local name=$1 start=$SECONDS; shift
    if output=$("$@" 2>&1); then
        print "ok      $name ($((SECONDS - start)) s)"
    else
        print "FAILED  $name"
        print -r -- "$output" | grep -vE '^\s+at |^$|^kotlin-logging|^> Run with|^> Get more|^warning: could not open' | head -40
        failed=1
    fi
}

# Raf iOS or Raf Android, where it stands beside this folder.
same_as() {
    if [[ -d $2 ]]; then
        step "the same as $1" python3 scripts/compare-siblings.py $3
    else
        print "skipped the same as $1: it is not at $2"
    fi
}

# The backend shares no module with the app, and has a copy of its own of the products' words.
same_products() {
    cmp data/src/commonMain/composeResources/files/shared/products.json \
        backend/app/src/main/resources/shared/products.json
}

# Four at a time: a dozen of Chrome together fell over halfway, and took no less time. On a busy computer one falls over
# even so, with tests it has not come to. What did not end is run once more then, and has to end.
browser_tests() {
    local run=(./gradlew -q --continue --max-workers=4 jsBrowserTest wasmJsBrowserTest) said
    # A Chrome that is made for tests, where there is one: macOS closes the other after half a minute without a window.
    local made=(~/.cache/puppeteer/chrome-headless-shell/*/*/chrome-headless-shell(N))
    [[ -z ${CHROME_BIN:-} && ${#made} -gt 0 ]] && export CHROME_BIN=${made[-1]}
    said=$("${run[@]}" 2>&1) && return
    print -r -- "$said"
    [[ $said == *"ChromeHeadless crashed"* ]] && "${run[@]}"
}

ios_app() {
    # The simulator alone: a device asks for a team to sign with.
    xcodebuild -quiet -project app/iosApp/iosApp.xcodeproj -scheme "Raf CMP" -configuration Debug \
        -destination "generic/platform=iOS Simulator" -derivedDataPath build/xcode ARCHS=arm64 build
}

step "words" python3 scripts/check-words.py
step "the backend's copy of products.json" same_products
same_as "Raf iOS" ${RAF_IOS:-../pantrix-raf-ios} ios
same_as "Raf Android" ${RAF_ANDROID:-../pantrix-raf-android} android
step "format and detekt" ./gradlew -q --continue lintKotlin detekt

if [[ ${1:-} != --read-only ]]; then
    # On the desktop the tests draw every screen too, and lay it beside the picture that is kept of it.
    step "backend" ./gradlew -q --continue :backend:app:test :backend:app:bootJar
    step "tests on the desktop, and the pictures" ./gradlew -q --continue jvmTest verifyRoborazziJvm
    step "Android app, and its lint" ./gradlew -q --continue :app:androidApp:assembleDebug :app:androidApp:lintDebug
    step "tests in an iOS simulator" ./gradlew -q --continue iosSimulatorArm64Test
    step "tests in a browser, JS and Wasm" browser_tests
    if [[ $OSTYPE == darwin* ]]; then step "iOS app" ios_app; fi
fi
exit $failed
