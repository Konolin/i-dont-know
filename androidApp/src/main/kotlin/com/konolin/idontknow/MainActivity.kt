package com.konolin.idontknow

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.POST_NOTIFICATIONS
import android.content.ActivityNotFoundException
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import com.konolin.idontknow.core.location.PermissionPrompt
import com.konolin.idontknow.core.location.ScreenPermissionLauncher
import com.konolin.idontknow.core.location.permissionAnswer
import com.konolin.idontknow.core.notifications.NotificationPrompt
import com.konolin.idontknow.core.notifications.ScreenNotificationPermission
import com.konolin.idontknow.core.storage.DialogFileSaver
import com.konolin.idontknow.core.storage.PickedDocument
import com.konolin.idontknow.core.storage.SaveDialog

class MainActivity : ComponentActivity() {
    private val shell by lazy { (application as ShellApplication).shell }
    private val fileSaver by lazy { shell.koin.get<DialogFileSaver>() }
    private val locationPermission by lazy { shell.koin.get<ScreenPermissionLauncher>() }
    private val notificationPermission by lazy { shell.koin.get<ScreenNotificationPermission>() }

    // Always registered, so that Android can deliver a place that was picked while the app wasn't running. A type of
    // its own would make some file apps add another ending to the name.
    private val picker =
        registerForActivityResult(CreateDocument("application/octet-stream")) { uri ->
            fileSaver.onPicked(uri?.let { PickedDocument(contentResolver, it) })
        }
    private val saveDialog =
        SaveDialog { name ->
            try {
                picker.launch(name)
                true
            } catch (_: ActivityNotFoundException) {
                // smell-ok: false is the answer for a phone without a file app
                false
            }
        }

    // Registered like the picker. The answer may arrive in a new activity, after the phone was turned.
    private val locationRequest =
        registerForActivityResult(RequestMultiplePermissions()) { granted ->
            val explains = shouldShowRequestPermissionRationale(ACCESS_COARSE_LOCATION)
            val answer = permissionAnswer(granted, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, explains)
            locationPermission.onAnswer(answer)
        }
    private val locationPrompt =
        object : PermissionPrompt {
            override fun wouldExplain() = shouldShowRequestPermissionRationale(ACCESS_COARSE_LOCATION)

            override fun show() = locationRequest.launch(arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION))
        }

    // Android 12 and older have no such prompt; the phone's setting alone decides there.
    private val notificationRequest =
        registerForActivityResult(RequestPermission()) { notificationPermission.onAnswer() }
    private val notificationPrompt =
        NotificationPrompt {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationRequest.launch(POST_NOTIFICATIONS)
            } else {
                notificationPermission.onAnswer()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // AC-48: the list of recent apps shows no content. Before Android 13 only FLAG_SECURE could do that, and it
        // would also stop the user's own screenshots.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) setRecentsScreenshotEnabled(false)
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent { App(shell, version) }
    }

    override fun onStart() {
        super.onStart()
        fileSaver.attach(saveDialog)
        locationPermission.attach(locationPrompt)
        notificationPermission.attach(notificationPrompt)
    }

    override fun onStop() {
        fileSaver.detach(saveDialog)
        locationPermission.detach(locationPrompt)
        notificationPermission.detach(notificationPrompt)
        super.onStop()
    }

    override fun onDestroy() {
        // Closed for good and not only turned, so an open save dialog has nobody left to answer.
        if (isFinishing) {
            fileSaver.onPicked(null)
            locationPermission.onAnswer(null)
            notificationPermission.onAnswer()
        }
        super.onDestroy()
    }
}
