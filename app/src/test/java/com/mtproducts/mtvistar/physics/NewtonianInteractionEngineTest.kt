package com.mtproducts.mtvistar.physics

import org.junit.Assert.assertEquals
import org.junit.Test

class NewtonianInteractionEngineTest {
    private val engine = NewtonianInteractionEngine()

    @Test fun impulseIsInverselyProportionalToMass() {
        val light = engine.applyNewtonImpulse(BodyState(massKg = 1f), Impulse(2f, 0f))
        val heavy = engine.applyNewtonImpulse(BodyState(massKg = 4f), Impulse(2f, 0f))
        assertEquals(2f, light.vx, 0.0001f)
        assertEquals(0.5f, heavy.vx, 0.0001f)
    }

    @Test fun torqueUsesRotationalInertia() {
        val body = engine.applyNewtonImpulse(
            BodyState(inertia = 0.5f),
            Impulse(0f, 0f, torqueNewtonMeterSeconds = 1f)
        )
        assertEquals(2f, body.angularVelocity, 0.0001f)
    }

    @Test fun integrationAdvancesPositionAndRotation() {
        val start = BodyState(vx = 2f, angularVelocity = 1f)
        val next = engine.step(start, 0.02f)
        assertEquals(0.04f, next.x, 0.0001f)
        assertEquals(0.02f, next.rotationRadians, 0.0001f)
    }
}
