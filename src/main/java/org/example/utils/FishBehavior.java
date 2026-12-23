package org.example.utils;

public enum FishBehavior {
    PULLING(0.8f, 0.3f),
    THRASHING(0.2f, 0.8f),
    BALANCED(0.5f, 0.5f);

    public final float strengthRatio;
    public final float targetAngle;

    FishBehavior(float strengthRatio, float targetAngle) {
        this.strengthRatio = strengthRatio;
        this.targetAngle = targetAngle;
    }
}
