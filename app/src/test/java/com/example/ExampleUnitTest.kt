package com.example

import com.example.data.installer.ApkInstaller
import com.example.ui.components.ShakeDetectorEngine
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for version comparisons and core logic.
 */
class ExampleUnitTest {
  @Test
  fun versionComparison_handlesStableAndPrereleaseSuffixes() {
    assertTrue(ApkInstaller.isVersionNewer("1.5.0-stable", "1.0.0"))
    assertTrue(ApkInstaller.isVersionNewer("1.5.1-stable", "1.5.0-stable"))
    assertTrue(ApkInstaller.isVersionNewer("1.5.2-stable", "1.5.1-stable"))
    assertTrue(ApkInstaller.isVersionNewer("1.5.0-stable", "1.5.0-beta"))
    assertTrue(ApkInstaller.isVersionNewer("1.5.0-rc1", "1.5.0-alpha"))
    assertFalse(ApkInstaller.isVersionNewer("1.5.1-stable", "1.5.1-stable"))
    assertFalse(ApkInstaller.isVersionNewer("1.5.0-beta", "1.5.0-stable"))
    assertFalse(ApkInstaller.isVersionNewer("1.4.9", "1.5.0-stable"))
  }

  @Test
  fun shakeDetectorEngine_detectsIntentionalShakesWithCooldown() {
    val engine = ShakeDetectorEngine()

    // Resting gravity (~1g) should never trigger
    assertFalse(engine.onAcceleration(0f, 9.81f, 0f, 1000L))
    assertFalse(engine.onAcceleration(0f, 9.81f, 0f, 1200L))

    // Two distinct shakes within window trigger modal
    assertFalse(engine.onAcceleration(24f, 0f, 0f, 2000L))
    assertTrue(engine.onAcceleration(-24f, 0f, 0f, 2250L))

    // Immediate subsequent shakes during cooldown are ignored
    assertFalse(engine.onAcceleration(26f, 0f, 0f, 2500L))
    assertFalse(engine.onAcceleration(-26f, 0f, 0f, 2700L))

    // Shakes after cooldown expire trigger again
    assertFalse(engine.onAcceleration(25f, 0f, 0f, 4500L))
    assertTrue(engine.onAcceleration(-25f, 0f, 0f, 4700L))
  }
}
