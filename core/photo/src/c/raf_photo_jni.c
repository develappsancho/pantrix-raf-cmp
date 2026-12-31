#include <jni.h>
#include "raf_photo.h"

JNIEXPORT void JNICALL
Java_com_pantrixapp_raf_core_photo_RafPhoto_sharpen(JNIEnv *env, jobject self, jobject pixels, jint count) {
    (void) self;
    raf_photo_sharpen(pixels == NULL ? NULL : (*env)->GetDirectBufferAddress(env, pixels), count);
}
