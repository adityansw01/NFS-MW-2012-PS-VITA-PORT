package com.example.nfsmwandroid

/** JNI bridge to the small original C++ prototype physics module. */
object NativeBridge {
    init {
        System.loadLibrary("nfsmw_core")
    }

    external fun reset()
    external fun step(steering: Float, throttle: Float, deltaSeconds: Float)
    external fun getSpeed(): Float
    external fun getLateral(): Float
}
