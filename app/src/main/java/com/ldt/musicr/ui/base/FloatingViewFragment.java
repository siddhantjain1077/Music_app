package com.ldt.musicr.ui.base;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.ContentView;
import androidx.annotation.LayoutRes;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;










public class FloatingViewFragment extends Fragment {
    private static final String SAVED_CANCELABLE = "android:cancelable";
    private static final String SAVED_SHOWS_DIALOG = "android:showsDialog";
    private static final String SAVED_BACK_STACK_ID = "android:backStackId";

    private boolean mShowsDialog = true;

    private boolean mViewDestroyed;
    private boolean mDismissed;
    private boolean mShownByMe;
    private boolean mCreatingDialog;
    private boolean mCancelable = true;

    private int mBackStackId = -1;

    private boolean mCallOnDismiss = false;
    private boolean mCallOnCancel = false;

    public FloatingViewFragment() {
        super();
    }

    @ContentView
    public FloatingViewFragment(@LayoutRes int contentLayoutId) {
        super(contentLayoutId);
    }

    public void setShowsDialog(boolean showsDialog) {
        mShowsDialog = showsDialog;
    }

    public boolean getShowsDialog() {
        return mShowsDialog;
    }

    public void show(@NonNull FragmentManager manager, @Nullable String tag) {
        mDismissed = false;
        mShownByMe = true;
        FragmentTransaction ft = manager.beginTransaction();
        ft.add(this, tag);
        ft.commit();
    }

    public void dismiss() {
        dismissInternal(false, false);
    }

    public void dismissAllowingStateLoss() {
        dismissInternal(true, false);
    }

    private void dismissInternal(boolean allowStateLoss, boolean fromOnDismiss) {
        if (mDismissed) {
            return;
        }

        mDismissed = true;
        mShownByMe = false;
        if (mDialogContainerView != null) {


            ViewParent parent = mDialogContainerView.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(mDialogContainerView);
            }
        }

        mViewDestroyed = true;
        if (mBackStackId >= 0) {
            getParentFragmentManager().popBackStack(mBackStackId,
                    FragmentManager.POP_BACK_STACK_INCLUSIVE);
            mBackStackId = -1;
        } else {
            FragmentTransaction ft = getParentFragmentManager().beginTransaction();
            ft.remove(this);
            if (allowStateLoss) {
                ft.commitAllowingStateLoss();
            } else {
                ft.commit();
            }
        }
    }

    @Nullable
    public ViewGroup getDialogContainerView() {
        return mDialogContainerView;
    }

    @NonNull
    public final ViewGroup requireDialogContainerView() {
        ViewGroup containerView = getDialogContainerView();
        if (containerView == null) {
            throw new IllegalStateException("PersistentDialogFragment " + this + " does not have a container view.");
        }
        return containerView;
    }

    public void setCancelable(boolean cancelable) {
        mCancelable = cancelable;
    }

    public boolean isCancelable() {
        return mCancelable;
    }

    private ViewGroup mDialogContainerView;

    public ViewGroup onCreateContainerView(@Nullable Bundle savedInstanceState) {
        ViewGroup appRootView = getAppRootView();
        FrameLayout containerView = new FrameLayout(appRootView.getContext());
        containerView.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        appRootView.addView(containerView);
        return containerView;
    }

    @NonNull
    @Override
    public LayoutInflater onGetLayoutInflater(@Nullable Bundle savedInstanceState) {
        LayoutInflater layoutInflater = super.onGetLayoutInflater(savedInstanceState);
        if (!mShowsDialog || mCreatingDialog) {
            return layoutInflater;
        }

        try {
            mCreatingDialog = true;
            mDialogContainerView = onCreateContainerView(savedInstanceState);
        } finally {
            mCreatingDialog = false;
        }
        return layoutInflater;
    }

    public int show(@NonNull FragmentTransaction transaction, @Nullable String tag) {
        mDismissed = false;
        mShownByMe = true;
        transaction.add(this, tag);
        mViewDestroyed = false;
        mBackStackId = transaction.commit();
        return mBackStackId;
    }

    public void showNow(@NonNull FragmentManager manager, @Nullable String tag) {
        mDismissed = false;
        mShownByMe = true;
        FragmentTransaction ft = manager.beginTransaction();
        ft.add(this, tag);
        ft.commitNow();
    }





    public ViewGroup getAppRootView() {
        return requireActivity().getWindow().getDecorView().findViewById(android.R.id.content);
    }

    public void onCancel() {

    }

    public void onDismiss() {
        if (!mViewDestroyed) {
            dismissInternal(true, true);
        }
    }

    public void dismissDialogContainerView() {
        ViewParent parent = mDialogContainerView.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(mDialogContainerView);
        }
        if (mCallOnDismiss) {
            onDismiss();
        }
    }

    public void cancelDialogContainerView() {
        dismissDialogContainerView();
        if (mCallOnCancel) {
            onCancel();
        }
    }

    @MainThread
    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        if (!mShowsDialog) {
            return;
        }

        View view = getView();
        if (mDialogContainerView != null) {
            if (view != null) {
                if (view.getParent() != null) {
                    throw new IllegalStateException(
                            "PersistentDialogFragment can not be attached to a container view");
                }

                mDialogContainerView.addView(view);
            }

            mCallOnCancel = true;
            mCallOnDismiss = true;
            if (savedInstanceState != null) {




            }

        }
    }

    @MainThread
    public void onStart() {
        super.onStart();
        if (mDialogContainerView != null) {
            mViewDestroyed = false;
        }
    }

    @MainThread
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (!mShownByMe) {


            mDismissed = false;
        }
    }

    @MainThread
    @Override
    public void onDetach() {
        super.onDetach();
        if (!mShownByMe && !mDismissed) {



            mDismissed = true;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {
            mCancelable = savedInstanceState.getBoolean(SAVED_CANCELABLE, true);
            mShowsDialog = savedInstanceState.getBoolean(SAVED_SHOWS_DIALOG, mShowsDialog);
            mBackStackId = savedInstanceState.getInt(SAVED_BACK_STACK_ID, -1);
        }

        requireActivity().getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (mCancelable) {
                    if (getParentFragmentManager().getPrimaryNavigationFragment() == FloatingViewFragment.this) {
                        requireActivity().finish();
                    } else {
                        dismiss();
                    }
                }
            }
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!mCancelable) {
            outState.putBoolean(SAVED_CANCELABLE, mCancelable);
        }
        if (!mShowsDialog) {
            outState.putBoolean(SAVED_SHOWS_DIALOG, mShowsDialog);
        }
        if (mBackStackId != -1) {
            outState.putInt(SAVED_BACK_STACK_ID, mBackStackId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mDialogContainerView != null) {
            mViewDestroyed = true;


            mCallOnDismiss = false;
            dismissDialogContainerView();
            if (!mDismissed) {
                onDismiss();
            }

            mDialogContainerView = null;
        }
    }
}