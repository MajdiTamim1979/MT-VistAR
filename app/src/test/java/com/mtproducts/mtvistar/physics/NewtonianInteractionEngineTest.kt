package com.mtproducts.mtvistar.physics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        val body = engine.applyNewtonImpulse(BodyState(inertia = 0.5f), Impulse(0f, 0f, 1f))
        assertEquals(2f, body.angularVelocity, 0.0001f)
    }

    @Test fun integrationAdvancesPositionAndRotation() {
        val next = engine.step(BodyState(vx = 2f, angularVelocity = 1f), 0.02f)
        assertEquals(0.04f, next.x, 0.0001f)
        assertEquals(0.02f, next.rotationRadians, 0.0001f)
    }

    @Test fun negativeMassAndInertiaAreClampedToStableMinimums() {
        val body = engine.applyNewtonImpulse(BodyState(massKg = -2f, inertia = 0f), Impulse(0.1f, 0f, 0.02f))
        assertEquals(2f, body.vx, 0.0001f)
        assertEquals(1f, body.angularVelocity, 0.0001f)
    }

    @Test fun integrationClampsLargeDeltaAndNeverReversesDampingVelocity() {
        val body = engine.step(BodyState(vx = 10f, vy = -4f), 5f)
        assertEquals(0.5f, body.x, 0.0001f)
        // A five-second input is bounded to 50 ms; damping is applied once
        // after position integration, so velocity is reduced but not erased.
        assertEquals(9.1f, body.vx, 0.0001f)
        assertEquals(-3.64f, body.vy, 0.0001f)
        assertTrue(body.x.isFinite())
        assertTrue(body.vx * 10f > 0f)
        assertTrue(body.vy * -4f > 0f)
    }
}
