package com.backend.api.modules.game.domain;

public class Board {
    private double xmin;
    private double xmax;
    private double ymin;
    private double ymax;

    public Board(double xmin, double xmax, double ymin, double ymax) {
        this.xmin = xmin;
        this.xmax = xmax;
        this.ymin = ymin;
        this.ymax = ymax;
    }

    public Board() {
        this.xmin = 1000;
        this.xmax = 3000;
        this.ymin = 200;
        this.ymax = 1800;
    }

    public double getXmin() { return xmin; }
    public void setXmin(double xmin) { this.xmin = xmin; }
    public double getXmax() { return xmax; }
    public void setXmax(double xmax) { this.xmax = xmax; }
    public double getYmin() { return ymin; }
    public void setYmin(double ymin) { this.ymin = ymin; }
    public double getYmax() { return ymax; }
    public void setYmax(double ymax) { this.ymax = ymax; }
}
