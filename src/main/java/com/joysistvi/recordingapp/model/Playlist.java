package com.joysistvi.recordingapp.model;

public class Playlist {
    private int id;
    private String name;
    private int userId;
    private boolean archived;

    public Playlist() {}

    public Playlist(String name, int userId) {
        this.name = name;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isArchived() {
        return archived;
    }

    public boolean getArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public Playlist(int id, String name, int userId, boolean archived) {
        this.id = id;
        this.name = name;
        this.userId = userId;
        this.archived = archived;
    }
}
