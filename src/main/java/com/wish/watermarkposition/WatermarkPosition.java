package com.wish.watermarkposition;

public enum WatermarkPosition {
    TOP_LEFT("top-left"),
    TOP_RIGHT("top-right"),
    TOP_CENTER("top-center"),
    BOTTOM_LEFT("bottom-left"),
    BOTTOM_RIGHT("bottom-right"),
    BOTTOM_CENTER("bottom-center"),
    LEFT_CENTER("left-center"),
    RIGHT_CENTER("right-center"),
    CENTER("center");

    private final String label;

    WatermarkPosition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}