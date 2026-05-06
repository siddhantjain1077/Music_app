package com.ldt.musicr.utils;

public class PlayerHolder {

    private static EqualizerManager equalizerManager;

    public static void setEqualizerManager(EqualizerManager manager) {
        equalizerManager = manager;
    }

    public static EqualizerManager getEqualizerManager() {
        return equalizerManager;
    }
}