package com.pantrixapp.raf.core.photo

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

/**
 * A browser runs C as WebAssembly. This is a module of one page of memory and one function, `sharpen`, which writes
 * past the end of it: `i32.const -1`, `i32.const 8`, `i32.store8`. The browser ends it with a `RuntimeError`.
 */
@OptIn(ExperimentalWasmJsInterop::class)
actual fun sharpenNothing() {
    js(
        """
        (() => {
            const code = new Uint8Array([
                0x00, 0x61, 0x73, 0x6d, 0x01, 0x00, 0x00, 0x00,
                0x01, 0x04, 0x01, 0x60, 0x00, 0x00,
                0x03, 0x02, 0x01, 0x00,
                0x05, 0x03, 0x01, 0x00, 0x01,
                0x07, 0x0b, 0x01, 0x07, 0x73, 0x68, 0x61, 0x72, 0x70, 0x65, 0x6e, 0x00, 0x00,
                0x0a, 0x0b, 0x01, 0x09, 0x00, 0x41, 0x7f, 0x41, 0x08, 0x3a, 0x00, 0x00, 0x0b
            ]);
            const module = new WebAssembly.Module(code);
            const photo = new WebAssembly.Instance(module);
            photo.exports.sharpen();
        })()
        """
    )
}
