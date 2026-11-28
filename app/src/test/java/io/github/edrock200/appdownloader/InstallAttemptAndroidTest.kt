package io.github.edrock200.appdownloader

import android.app.Application
import android.content.Intent
import android.content.pm.PackageInstaller
import io.github.edrock200.appdownloader.data.EntryRepository
import io.github.edrock200.appdownloader.data.InstallMethod
import io.github.edrock200.appdownloader.data.Settings
import io.github.edrock200.appdownloader.data.Silora
import io.github.edrock200.appdownloader.install.InstallAttempt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import org.robolectric.util.ReflectionHelpers
import java.io.File
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [33])
class InstallAttemptAndroidTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val repository by lazy { EntryRepository(context) }
    private fun controller() = AppController(context, repository, Settings(context), scope)

    @After fun cleanup() { scope.cancel() }

    @Test fun vanishedSessionOnRestartLeavesTheApkReady() = runBlocking {
        val attempt = stage()
        val controller = controller()
        assertTrue(controller.isBusy(Silora.ID))
        controller.reconcileInstallAttempts().join()
        assertFalse(controller.isBusy(Silora.ID))
        assertEquals(attempt.filePath, controller.waitingUpdates().single().readyFile)
        assertNull(EntryRepository(context).get(Silora.ID)?.installAttempt)
    }

    @Test fun lateFailureIsIgnoredAndLateSuccessIsRecordedOnceWithoutReplacingTheNewAttempt() = runBlocking {
        val attempt = stage()
        val controller = controller()
        controller.onInstallFailed(Silora.ID, PackageInstaller.STATUS_FAILURE_ABORTED, null, attemptId = "older").join()
        repeat(2) {
            controller.onInstallSucceeded(Silora.ID, "old-tag", 100, null, attemptId = "older",
                versionName = "older build").join()
        }
        val entry = repository.get(Silora.ID)!!
        assertEquals(attempt, entry.installAttempt)
        assertEquals(attempt.filePath, entry.readyFile)
        assertEquals("older", entry.history.single().attemptId)
        assertEquals(OpState.Installing, controller.ops.value[Silora.ID])
    }

    @Test fun confirmationWithoutAForegroundActivityPreservesTheDownload() = runBlocking {
        val attempt = stage()
        val controller = controller()
        controller.onInstallNeedsConfirmation(Silora.ID, attempt.id, -1, Intent(), false, null).join()
        assertFalse(controller.isBusy(Silora.ID))
        assertEquals(attempt.filePath, controller.waitingUpdates().single().readyFile)
        assertTrue(File(attempt.filePath).isFile)
    }

    @Test fun returningFromConfirmationKeepsAnActiveInstallSession() = runBlocking {
        val installer = context.packageManager.packageInstaller
        val sessionId = installer.createSession(PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL))
        val session = requireNotNull(installer.getSessionInfo(sessionId))
        ReflectionHelpers.setField(session, "active", false)
        val attempt = stage(sessionId = sessionId)
        val controller = controller()
        controller.setInstallConfirmationHost {}
        controller.onInstallNeedsConfirmation(Silora.ID, attempt.id, sessionId, Intent(), false, null).join()
        controller.setInstallConfirmationHost(null)
        ReflectionHelpers.setField(session, "active", true)
        controller.setInstallConfirmationHost {}
        controller.reconcileInstallAttempts().join()

        assertNotNull(installer.getSessionInfo(sessionId))
        assertEquals(attempt.copy(needsConfirmation = true), repository.get(Silora.ID)?.installAttempt)
        assertTrue(controller.isBusy(Silora.ID))
    }

    @Test fun inactiveLostConfirmationBecomesRetryableAfterRecoveryWindow() = runBlocking {
        val installer = context.packageManager.packageInstaller
        val sessionId = installer.createSession(PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL))
        ReflectionHelpers.setField(requireNotNull(installer.getSessionInfo(sessionId)), "active", false)
        val attempt = stage(sessionId = sessionId, needsConfirmation = true)
        val controller = controller()
        controller.reconcileInstallAttempts().join()
        assertEquals(attempt, repository.get(Silora.ID)?.installAttempt)
        assertNotNull(installer.getSessionInfo(sessionId))

        ShadowSystemClock.advanceBy(Duration.ofMinutes(1))
        controller.reconcileInstallAttempts().join()
        assertNull(installer.getSessionInfo(sessionId))
        assertFalse(controller.isBusy(Silora.ID))
        assertEquals(attempt.filePath, controller.waitingUpdates().single().readyFile)
    }

    @Test fun backgroundConfirmationIsRememberedForThisBuild() = runBlocking {
        val attempt = stage(background = true)
        controller().onInstallNeedsConfirmation(Silora.ID, attempt.id, -1, Intent(), true, null).join()
        val saved = EntryRepository(context).get(Silora.ID)!!
        assertNull(saved.installAttempt)
        assertEquals(attempt.versionCode, saved.backgroundInstallBlock?.versionCode)
        assertEquals(true, saved.backgroundInstallBlock?.needsConfirmation)
    }

    @Test fun readyPromptIsOfferedOnceForEachNewVersionAcrossSettingsInstances() {
        assertTrue(Settings(context).markReadyPromptShown(101))
        assertFalse(Settings(context).markReadyPromptShown(101))
        assertTrue(Settings(context).markReadyPromptShown(102))
    }

    private suspend fun stage(
        background: Boolean = false,
        sessionId: Int = 999,
        needsConfirmation: Boolean = false,
    ): InstallAttempt {
        val apk = File(context.cacheDir, "attempt.apk").apply { writeText("staged bytes") }
        val attempt = InstallAttempt("current", InstallMethod.STANDARD, Silora.PACKAGE, apk.absolutePath,
            "new build", 200, "new-tag", background, null, null, null, System.currentTimeMillis(),
            sessionId = sessionId, needsConfirmation = needsConfirmation)
        repository.update(Silora.ID) {
            it.copy(readyFile = apk.absolutePath, readyVersionCode = 200, readyTag = "new-tag", installAttempt = attempt)
        }
        return attempt
    }
}
