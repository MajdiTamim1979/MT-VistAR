package com.mtproducts.mtvistar.physics

import kotlin.math.max

data class BodyState(
    val massKg: Float = 1f,
    val inertia: Float = 0.4f,
    val x: Float = 0f,
    val y: Float = 0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val rotationRadians: Float = 0f,
    val angularVelocity: Float = 0f
)

data class Impulse(
    val xNewtonSeconds: Float,
    val yNewtonSeconds: Float,
    val torqueNewtonMeterSeconds: Float = 0f
)

/**
 * Deterministic impulse integrator. Linear impulse changes momentum (J = m * delta-v);
 * angular impulse changes angular momentum (L = I * delta-omega).
 * It deliberately creates no particles or decorative airborne objects.
 */
class NewtonianInteractionEngine(
    private val linearDampingPerSecond: Float = 1.8f,
    private val angularDampingPerSecond: Float = 2.4f
) {
    fun applyNewtonImpulse(body: BodyState, impulse: Impulse): BodyState {
        val mass = max(body.massKg, 0.05f)
        val inertia = max(body.inertia, 0.02f)
        return body.copy(
            vx = body.vx + impulse.xNewtonSeconds / mass,
            vy = body.vy + impulse.yNewtonSeconds / mass,
            angularVelocity = body.angularVelocity + impulse.torqueNewtonMeterSeconds / inertia
        )
    }

    fun step(body: BodyState, deltaSeconds: Float): BodyState {
        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        val linearRetention = (1f - linearDampingPerSecond * dt).coerceAtLeast(0f)
        val angularRetention = (1f - angularDampingPerSecond * dt).coerceAtLeast(0f)
        return body.copy(
            x = body.x + body.vx * dt,
            y = body.y + body.vy * dt,
            vx = body.vx * linearRetention,
            vy = body.vy * linearRetention,
            rotationRadians = body.rotationRadians + body.angularVelocity * dt,
            angularVelocity = body.angularVelocity * angularRetention
        )
    }
}
