package com.ldt.musicr.util;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.annotation.RequiresApi;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;


import com.ldt.musicr.R;

import java.io.File;
import java.util.ArrayList;

import es.dmoral.toasty.Toasty;

import static android.content.Context.VIBRATOR_SERVICE;

public class Tool {
    private static final String TAG="Tool";

    private static Tool tool;
    private Context context;

    public static int ColorOne = getMostCommonColor();
    public static int ColorTwo = getBaseColor();
    public static float AlphaOne = 1;
    public static float AlphaTwo = 1;

    public static void init(Context context) {
        if(tool==null) tool = new Tool();
        tool.context = context;
        Tool.getScreenSize(context);

    }

    public static void vibrate(Context context) {
        if(context==null) return;
        Vibrator vibrator = (Vibrator) context.getSystemService(VIBRATOR_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(50);
        }
    }

    public void destroy() {

        clear();
        context = null;
        tool = null;
    }
    public static Tool getInstance() {
        return tool;
    }

    private ArrayList<WallpaperChangedNotifier> notifiers = new ArrayList<>();
    private ArrayList<Boolean> CallFirstTime = new ArrayList<>();
    public void AddWallpaperChangedNotifier(WallpaperChangedNotifier notifier) {
        notifiers.add(notifier);
        CallFirstTime.add(false);
    }
    public void clear() {
        notifiers.clear();
    }
    public void remove(WallpaperChangedNotifier notifier) {
        notifiers.remove(notifier);
    }

    public interface WallpaperChangedNotifier {
        void onWallpaperChanged(Bitmap original, Bitmap blur) ;
    }

    private Bitmap originalWallPaper;
    private Bitmap blurWallPaper;
    private Bitmap getActiveWallPaper()
    {
        final WallpaperManager wallpaperManager = WallpaperManager.getInstance(context);
        final Drawable wallpaperDrawable = wallpaperManager.getDrawable();

        Bitmap bmp = ((BitmapDrawable)wallpaperDrawable).getBitmap();
        if(bmp.getWidth()>0) return bmp.copy(bmp.getConfig(),true);
        return Bitmap.createBitmap(150,150, Bitmap.Config.ARGB_8888);
    }

    private Bitmap blurWallBitmap() {
        return BitmapEditor.getBlurredWithGoodPerformance(context,originalWallPaper,1,12,1.6f);
    }






























    public static int lighter(int color, float factor) {
        int red = (int) ((Color.red(color) * (1 - factor) / 255 + factor) * 255);
        int green = (int) ((Color.green(color) * (1 - factor) / 255 + factor) * 255);
        int blue = (int) ((Color.blue(color) * (1 - factor) / 255 + factor) * 255);
        return Color.argb(Color.alpha(color), red, green, blue);
    }


    private boolean mDarkWallpaper = false;
    private int mAverageColor = Color.WHITE;
    public int getAverageColor() {
        return mAverageColor;
    }
    public boolean isDarkWallpaper() {
        return mDarkWallpaper;
    }
    public static int getContrastVersionForColor(int color) {
        float[] hsv = new float[3];
        Color.RGBToHSV(Color.red(color), Color.green(color), Color.blue(color),
                hsv);
        if (hsv[2] < 0.5) {
            hsv[2] = 0.7f;
        } else {
            hsv[2] = 0.3f;
        }
        hsv[1] = hsv[1] * 0.2f;
        return Color.HSVToColor(hsv);
    }


    private static int GlobalColor = 0xffff4081;
    private static int SurfaceColor =0xff007AFF;
    public static void setSurfaceColor(int globalColor) {
        SurfaceColor = ColorReferTo(globalColor);

    }





    public static boolean WHITE_TEXT_THEME = true;
    public static int getBaseColor() {
        return SurfaceColor;
    }
    public static void setMostCommonColor(int globalColor)
    {
        GlobalColor = globalColor;
    }





    public static int getMostCommonColor()
    {
        return GlobalColor;
    }

    public static void setOneDps(float width) {
        oneDPs =width;
        Log.d(TAG, "oneDps = " + oneDPs);
    }
    public static int getHeavyColor() {
        switch (SurfaceColor) {
            case 0xffFF3B30 : return 0xff770000;
            case 0xffFF9500 : return 0xff923C00;
            case 0xffFFCC00 : return  0xffAF8700;
            case 0xff4CD964 :return 0xff005800;
            case 0xff5AC8FA: return 0xff0058AA;
            case 0xff007AFF: return 0xff00218B;
            case 0xff5855D6: return 0xff162EA6;
            default:
                return  0xffb60024;
        }
    }
    public static int getHeavyColor(int color_in7_basic) {
        switch (color_in7_basic) {
            case 0xffFF3B30 : return 0xff770000;
            case 0xffFF9500 : return 0xff923C00;
            case 0xffFFCC00 : return  0xff802D00;
            case 0xff4CD964 :return 0xff005800;
            case 0xff5AC8FA: return 0xff0058AA;
            case 0xff007AFF: return 0xff00218B;
            case 0xff5855D6: return 0xff162EA6;
            default:
                return  0xffb60024;
        }
    }
    public static class Avatar {
        public static int getDevideSize(int sizeUWant, Bitmap original) {
            float sizeYouWant= sizeUWant;
            int original_width = original.getWidth();
            int original_height = original.getHeight();
            int sizeOriginal = (original_height < original_width) ? original_width : original_height;
            float devided = (sizeOriginal/sizeYouWant);

            int i=1;
            while (true)
            {
                if(devided<i)
                    break;
                else i*=2;
            }

            if((devided-i/2)<(1/6.0f*i))
                i/=2;
            return i;
        }
    }
    public static int ColorReferTo(int cmc) {
        float[] hsv = new float[3];
        Color.colorToHSV(cmc, hsv);

        float alpha_7basic = hsv[1];
        float toEight = hsv[0] / 45 + 0.5f;
        if (toEight > 8 | toEight <= 1) return 0xffFF3B30;
        if (toEight <= 2) return 0xffFF9500;
        if (toEight <= 3) return 0xffFFCC00;
        if (toEight <= 4) return 0xff4CD964;
        if (toEight <= 5) return 0xff5AC8FA;
        if (toEight <= 6) return 0xff007AFF;
        if (toEight <= 7) return 0xff5855D6;
        return 0xffFF2D55;
    }
    public static int Path_Is_Exist(String dir_path)
    {
        File dir = new File(dir_path);
        if(!dir.exists()) return -1;
        if(dir.isDirectory()) return 1;
        if(dir.isFile()) return  2;
        return 0;
    }
    public static int StatusHeight = -1;
    public static int getStatusHeight(Resources myR)
    {
        if(StatusHeight!=-1) return StatusHeight;
        int height;
        int idSbHeight = myR.getIdentifier("status_bar_height", "dimen", "android");
        if (idSbHeight > 0) {
            height = myR.getDimensionPixelOffset(idSbHeight);

        } else {
            height = 0;

        }
        StatusHeight =height;
        return StatusHeight;
    }
    public static float getPixelsFromDPs(Context activity, int dps){





        Resources r = activity.getResources();






































        return (TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dps, r.getDisplayMetrics()));
    }
    public static float getOneDps(Context context)
    {
        if(oneDPs !=-1) return oneDPs;

        oneDPs = getPixelsFromDPs(context,1);
        return oneDPs;
    }
    public static float oneDPs =-1;
    public static int getDpsFromPixel(Activity activity,int px) {
        DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
        return Math.round(px / (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
    }
    static int[] screenSize;
    static float[] screenSizeInDp;
    public static boolean HAD_GOT_SCREEN_SIZE = false;
    public static int[] getScreenSize(Context context)
    {
        if(!HAD_GOT_SCREEN_SIZE) {
            Point p = new Point();
            Display d = ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
            d.getRealSize(p);
            int width = p.x;
            int height = p.y;
            screenSize = new int[] {width,height};
            screenSizeInDp = new float[] {(width+0.0f)/getOneDps(context),(height+0.0f)/getOneDps(context)};
            HAD_GOT_SCREEN_SIZE = true;
        }
        return screenSize;
    }
    public static int[] getScreenSize(boolean sure) {
        return screenSize;
    }

    public static int[] getRefreshScreenSize(Context context)
    {
        HAD_GOT_SCREEN_SIZE = false;
        return getScreenSize(context);
    }

    public static float[] getScreenSizeInDp(Context context)
    {
        if(!HAD_GOT_SCREEN_SIZE) getScreenSize(context);
        return screenSizeInDp;
    }


    public static boolean hasSoftKeys(WindowManager windowManager){
        Display d = windowManager.getDefaultDisplay();

        DisplayMetrics realDisplayMetrics = new DisplayMetrics();
        d.getRealMetrics(realDisplayMetrics);

        int realHeight = realDisplayMetrics.heightPixels;
        int realWidth = realDisplayMetrics.widthPixels;

        DisplayMetrics displayMetrics = new DisplayMetrics();
        d.getMetrics(displayMetrics);

        int displayHeight = displayMetrics.heightPixels;
        int displayWidth = displayMetrics.widthPixels;

        return (realWidth - displayWidth) > 0 || (realHeight - displayHeight) > 0;
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    public static int getNavigationHeight(Activity activity)
    {

        int navigationBarHeight = 0;
        int resourceId = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId > 0) {
            navigationBarHeight = activity.getResources().getDimensionPixelSize(resourceId);
        }
        if(!hasSoftKeys(activity.getWindowManager())) return 0;
        return  navigationBarHeight;
    }
    public static String convertByteArrayToString(byte[] b)
    {
        StringBuilder r = new StringBuilder();
        int len = b.length;
        for(int i=0;i<len;i++)
            if(i!=len-1) r.append(Integer.toHexString(b[i])).append(":");
            else r.append(b[i]);
        return r.toString();
    }
    public static void showToast(Context context,String text, int time)
    {
      final Toast toast;

      toast = Toasty.custom(context,text, R.drawable.emoticon_excited,R.color.library_back_color,time,true,true);

        toast.show();
    }
    private static boolean drawn = false;

    public static boolean isDrawn() {
        return drawn;
    }

    public static void setDrawn(boolean Drawn) {
        drawn = Drawn;
    }
    private static boolean splashGone = false;

    public static boolean isSplashGone() {
        return splashGone;
    }

    public static void setSplashGone(boolean splashGone) {
        Tool.splashGone = splashGone;
    }
    public static String getStringTagForView(View v){


        Object tagObject = v.getTag();
        return String.valueOf(tagObject);
    }

}