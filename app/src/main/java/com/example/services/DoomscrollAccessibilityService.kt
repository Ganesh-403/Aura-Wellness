package com.example.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.util.Log

class DoomscrollAccessibilityService : AccessibilityService() {

    private var lastScrollTime: Long = 0
    private var scrollCount: Int = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_VIEW_SCROLLED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
        }
        serviceInfo = info
        Log.d("DoomscrollService", "AI Real-time Doomscroll Parser Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastScrollTime < 1000) {
                scrollCount++
            } else {
                scrollCount = 1
            }
            lastScrollTime = currentTime

            // If continuous rapid scrolling is detected (e.g. 5 scrolls within a short window)
            // we broadcast a threshold warning to the ViewModel/UI
            if (scrollCount > 10) {
                Log.w("DoomscrollService", "High velocity scroll detected. Emitting alert.")
                // Typically you'd send a broadcast or use a singleton Flow to inform the UI overlay
            }
        }
    }

    override fun onInterrupt() {
        Log.d("DoomscrollService", "AI Parser Interrupted")
    }
}
