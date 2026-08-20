package com.backend.api.modules.game.domain;

public class Player {
    private String sessionId;
    private double x;
    private double y;

    public Player(String sessionId, double x, double y) {
        this.sessionId = sessionId;
        this.x = x;
        this.y = y;
    }

    public Player(String id) {
        this.sessionId = id;
        this.x = 2000;
        this.y = 1000;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
}
