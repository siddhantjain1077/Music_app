package com.ldt.musicr.ui.playingqueue;
import android.content.Context;
import androidx.loader.content.AsyncTaskLoader;







public abstract class WrappedAsyncTaskLoader<D> extends AsyncTaskLoader<D> {

    private D mData;






    public WrappedAsyncTaskLoader(Context context) {
        super(context);
    }




    @Override
    public void deliverResult(D data) {
        if (!isReset()) {
            this.mData = data;
            super.deliverResult(data);
        } else {

        }
    }




    @Override
    protected void onStartLoading() {
        super.onStartLoading();
        if (this.mData != null) {
            deliverResult(this.mData);
        } else if (takeContentChanged() || this.mData == null) {
            forceLoad();
        }
    }




    @Override
    protected void onStopLoading() {
        super.onStopLoading();

        cancelLoad();
    }




    @Override
    protected void onReset() {
        super.onReset();

        onStopLoading();
        this.mData = null;
    }
}
