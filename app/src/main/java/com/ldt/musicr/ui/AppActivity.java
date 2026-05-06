package com.ldt.musicr.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import androidx.annotation.NonNull;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.ldt.musicr.ui.widget.viewpager.GestureControlViewPager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.util.Log;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.ldt.musicr.App;
import com.ldt.musicr.R;
import com.ldt.musicr.service.MusicPlayerRemote;
import com.ldt.musicr.ui.intro.IntroController;

import com.ldt.musicr.ui.nowplaying.NowPlayingLayerFragment;
import com.ldt.musicr.ui.playingqueue.PlayingQueueLayerFragment;
import com.ldt.musicr.ui.maintab.BackStackController;
import com.ldt.musicr.util.PreferenceUtil;


public class AppActivity extends MusicServiceActivity {
    private static final String TAG = "AppActivity";
    private static final int CODE_PERMISSIONS_WRITE_STORAGE = 1;

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "onServiceConnected");
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onServiceConnected();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onServiceConnected();
    }

    @Override
    public void onServiceDisconnected() {
        super.onServiceDisconnected();
        Log.d(TAG, "onServiceDisconnected");
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onServiceDisconnected();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onServiceDisconnected();
    }

    @Override
    public void onQueueChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onQueueChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onQueueChanged();
    }

    @Override
    public void onPlayingMetaChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onPlayingMetaChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onPlayingMetaChanged();
    }

    @Override
    public void onPlayStateChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onPlayStateChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onPlayStateChanged();
    }

    @Override
    public void onRepeatModeChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onRepeatModeChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onRepeatModeChanged();
    }

    @Override
    public void onShuffleModeChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onShuffleModeChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onShuffleModeChanged();
    }

    @Override
    public void onMediaStoreChanged() {
        if(mNowPlayingLayerFragment!=null) mNowPlayingLayerFragment.onMediaStoreChanged();
        if(mPlayingQueueLayerFragment!=null) mPlayingQueueLayerFragment.onMediaStoreChanged();
    }

    public void setPermissionListener(PermissionListener mPermissionListener) {
        this.mPermissionListener = mPermissionListener;
    }

    public void removePermissionListener() {
        this.mPermissionListener = null;
    }

    PermissionListener mPermissionListener;

    public interface PermissionListener {
        void onPermissionGranted();
        void onPermissionDenied();
    }

    public void requestPermission() {
        requestPermissions();
    }

    public boolean checkSelfPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            onPermissionGranted();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, CODE_PERMISSIONS_WRITE_STORAGE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case CODE_PERMISSIONS_WRITE_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    onPermissionGranted();
                } else onPermissionDenied();
                break;
        }
    }

    private void onPermissionGranted() {
        if (mPermissionListener != null) mPermissionListener.onPermissionGranted();
    }

    private void onPermissionDenied() {
        if (mPermissionListener != null) mPermissionListener.onPermissionDenied();
    }

    IntroController mIntroController;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (!com.ldt.musicr.App.getInstance().getPreferencesUtility().isFirstTime()) {
            App.getInstance().getPreferencesUtility().notFirstTime();
            setTheme(R.style.AppTheme);
            Log.d(TAG, "onCreate: not the first time");
        } else Log.d(TAG, "onCreate: the first time");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layout);
        mAppRootView = findViewById(R.id.appRoot);
        initView();
        mIntroController = new IntroController();
        mIntroController.init(this, savedInstanceState);

        initNowPlayingLayer();
        initPlayingQueueLayer();

        handleIntent(getIntent());

        requestPermissions();
    }

    public ConstraintLayout mAppRootView;
    private FrameLayout mLayerContainer;

    public NowPlayingLayerFragment mNowPlayingLayerFragment;
    public PlayingQueueLayerFragment mPlayingQueueLayerFragment;

    public NowPlayingLayerFragment getNowPlayingController() {
        return mNowPlayingLayerFragment;
    }

    public PlayingQueueLayerFragment getPlayingQueueLayerFragment() {
        return mPlayingQueueLayerFragment;
    }

    private void initView() {
        mLayerContainer = findViewById(R.id.layer_container);

        mAppRootView.post(new Runnable() {
            @Override
            public void run() {
                mCardLayerController = new CardLayerController(AppActivity.this);
                mCardLayerController.init(mLayerContainer, mBackStackController, mNowPlayingLayerFragment, mPlayingQueueLayerFragment);
                mBackStackController.attachBottomNavigationView(AppActivity.this);
            }
        });
    }

    public CardLayerController getCardLayerController() {
        return mCardLayerController;
    }

    CardLayerController mCardLayerController;

    private void initNowPlayingLayer() {
        mNowPlayingLayerFragment = new NowPlayingLayerFragment();
    }

    private void initPlayingQueueLayer() {
        mPlayingQueueLayerFragment = new PlayingQueueLayerFragment();
    }

    public void setTheme(boolean isWhite) {
        // Mocking or implementing if needed by NowPlayingLayerFragment
    }

    public int[] getCurrentSystemInsets() {
        return com.ldt.musicr.common.AppConfig.getSystemBarsInset();
    }

    public void popUpPlaylistTab() {
        if(mCardLayerController!=null) {
            mCardLayerController.getMyAttr(mPlayingQueueLayerFragment).animateToMax();
        }
    }

    public void showMainUI() {
        if(mLayerContainer!=null) mLayerContainer.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (!mBackStackController.onBackPressed())
            super.onBackPressed();
    }

    public BackStackController getBackStackController() {
        return mBackStackController;
    }

    private final BackStackController mBackStackController = new BackStackController();

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(@Nullable Intent intent) {
        if (intent == null) return;
        String mimeType = intent.getType();
        boolean intentProcessed = false;

        if (intent.getAction() != null && intent.getAction().equals(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)) {
            // handle search intent
        }

        if (intent.getData() != null) {
            Uri uri = intent.getData();
            if (uri != null && uri.toString().length() > 0) {
                MusicPlayerRemote.playFromUri(uri);
                intentProcessed = true;
            }
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (mCardLayerController != null && mCardLayerController.dispatchOnTouchEvent(mAppRootView, ev))
            return true;
        return super.dispatchTouchEvent(ev);
    }

    public boolean dispatchOnTouchEvent(MotionEvent event) {
        return dispatchTouchEvent(event);
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mCardLayerController != null) mCardLayerController.onConfigurationChanged(newConfig);
    }
}
