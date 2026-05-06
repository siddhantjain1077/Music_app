package com.ldt.musicr.utils;

import android.media.audiofx.Equalizer;

public class EqualizerManager {

    private Equalizer equalizer;

    public void init(int audioSessionId) {
        equalizer = new Equalizer(0, audioSessionId);
        equalizer.setEnabled(true);
    }

    public short getNumberOfBands() {
        return equalizer.getNumberOfBands();
    }

    public short[] getBandLevelRange() {
        return equalizer.getBandLevelRange(); // min, max
    }

    public void setBandLevel(short band, short level) {
        equalizer.setBandLevel(band, level);
    }

    public short getBandLevel(short band) {
        return equalizer.getBandLevel(band);
    }

    public void release() {
        if (equalizer != null) {
            equalizer.release();
        }
    }
}