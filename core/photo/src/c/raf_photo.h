#ifndef RAF_PHOTO_H
#define RAF_PHOTO_H

#include <stdint.h>

// Sharpens the pixels of a photo in place. It does not look whether it was given any.
static inline void raf_photo_sharpen(uint8_t *pixels, int32_t count) {
    // Volatile, for the write to be made whatever the compiler thinks of it: the scenario of a native crash is this line.
    volatile uint8_t *out = pixels;
    for (int32_t i = 0; i < count; i++) {
        out[i] = (uint8_t) (out[i] + 8);
    }
}

#endif
