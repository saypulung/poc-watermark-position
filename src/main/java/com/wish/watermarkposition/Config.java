package com.wish.watermarkposition;

public class Config {
    public String position;
    public double margin_x_ratio;
    public double margin_y_ratio;
    public double scale_ratio;

    public Config(String position, double mx, double my, double scale) {
        this.position = position;
        this.margin_x_ratio = mx;
        this.margin_y_ratio = my;
        this.scale_ratio = scale;
    }
}
