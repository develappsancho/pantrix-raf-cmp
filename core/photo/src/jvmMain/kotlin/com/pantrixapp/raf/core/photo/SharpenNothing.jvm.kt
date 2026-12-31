package com.pantrixapp.raf.core.photo

/**
 * Java's own C code writes to memory that is no one's, and all of Java closes with it. The app brings no C of its own
 * along here: it would have to be built on each of the three systems.
 */
actual fun sharpenNothing() {
    val unsafe = Class.forName("sun.misc.Unsafe")
    val own = unsafe.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null)
    val setMemory = unsafe.getMethod("setMemory", Long::class.java, Long::class.java, Byte::class.java)
    setMemory.invoke(own, 0L, PIXELS.toLong(), 0.toByte())
}
