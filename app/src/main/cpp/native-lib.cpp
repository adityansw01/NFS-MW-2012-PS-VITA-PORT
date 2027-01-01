#include <jni.h>
#include <algorithm>

// Original sample vehicle state. It is not code from the commercial game.
namespace {
struct CarState {
    float speed = 0.0f;
    float steering = 0.0f;
    float lateral = 0.0f;
};
CarState car;
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_nfsmwandroid_NativeBridge_reset(JNIEnv*, jobject) {
    car = CarState{};
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_nfsmwandroid_NativeBridge_step(
    JNIEnv*, jobject, jfloat steer, jfloat throttle, jfloat delta_seconds) {
    const float dt = std::clamp(delta_seconds, 0.0f, 0.05f);
    car.steering = std::clamp(steer, -1.0f, 1.0f);
    const float safe_throttle = std::clamp(throttle, 0.0f, 1.0f);
    car.speed = std::clamp(
        car.speed + safe_throttle * 5.0f * dt - 1.8f * dt,
        0.0f, 55.0f);
    car.lateral = std::clamp(
        car.lateral + car.steering * (0.7f + car.speed * 0.025f) * dt,
        -4.0f, 4.0f);
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_example_nfsmwandroid_NativeBridge_getSpeed(JNIEnv*, jobject) {
    return car.speed;
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_example_nfsmwandroid_NativeBridge_getLateral(JNIEnv*, jobject) {
    return car.lateral;
}
