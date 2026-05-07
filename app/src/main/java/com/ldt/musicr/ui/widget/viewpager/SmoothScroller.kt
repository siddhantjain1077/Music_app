package com.ldt.musicr.ui.widget.viewpager

import android.content.Context
import android.view.animation.DecelerateInterpolator
import android.widget.Scroller








class SmoothScroller(context: Context, durationScroll: Int) : Scroller(context, DecelerateInterpolator()) {
    private var durationScrollMillis = 1
    override fun startScroll(startX: Int, startY: Int, dx: Int, dy: Int, duration: Int) {
        super.startScroll(startX, startY, dx, dy, durationScrollMillis)
    }

    init {
        durationScrollMillis = durationScroll
    }
}