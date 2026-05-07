package com.ldt.musicr.ui.widget.viewpager

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager
import java.lang.ref.WeakReference













open class SmoothScrollerViewPager : GestureControlViewPager {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    private var initialXValue = 0f
    var direction: Int = SwipeDirection_ALL
    private var ownScroller: SmoothScroller? = null

    init {
        setScrollDuration(275)
        isSwipeGestureEnabled = true
        direction = SwipeDirection_ALL
    }

    fun setScrollDuration(millis: Int) {
        try {
            val viewpager: Class<*> = ViewPager::class.java
            val scroller = viewpager.getDeclaredField("mScroller")
            scroller.isAccessible = true
            val wr: WeakReference<Context> = WeakReference(getContext())
            ownScroller = SmoothScroller(wr.get()!!, millis)
            scroller[this] = ownScroller
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        return if (isSwipeAllowed(ev)) {
            super.onTouchEvent(ev)
        } else false
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return if (isSwipeAllowed(ev)) {
            try {
                super.onInterceptTouchEvent(ev)
            } catch (e: Exception) {
                false
            }
        } else false
    }

    private fun isSwipeAllowed(event: MotionEvent): Boolean {
        if (direction == SwipeDirection_ALL) return true
        if (direction == SwipeDirection_NONE)
            return false
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            initialXValue = event.getX()
            return true
        }
        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            try {
                val diffX: Float = event.getX() - initialXValue
                if (diffX > 0 && direction == SwipeDirection_RIGHT) {

                    return false
                } else if (diffX < 0 && direction == SwipeDirection_LEFT) {

                    return false
                }
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }
        return true
    }

    companion object {
        const val SwipeDirection_RIGHT = 1
        const val SwipeDirection_LEFT = 2
        const val SwipeDirection_ALL = 0
        const val SwipeDirection_NONE = -1
        const val SCROLL_MODE_DEFAULT = 250
        const val SCROLL_MODE_MEDIUM = 750
        const val SCROLL_MODE_SLOW = 1000
        const val SCROLL_MODE_ULTRA_SLOW = 2000
    }
}