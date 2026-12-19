package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongRepositoryImpl implements SongRepository {
    private final DbConnection db;
    public SongRepositoryImpl(DbConnection db) { this.db = db; }

    private List<Song> querySongs(String sql, String keyword) {
        List<Song> songs = new ArrayList<>();
        try (Connection c = db.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            if (keyword != null) p.setString(1, "%" + keyword + "%");
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) songs.add(readSong(r));
            }
        } catch (SQLException e) { System.err.println("Song repository error: " + e.getMessage()); }
        return songs;
    }
    private Song readSong(ResultSet r) throws SQLException {
        return new Song(r.getInt("id"), r.getString("title"), r.getString("genre"),
                r.getString("length"), r.getInt("album_id"), r.getString("album_name"),
                r.getBoolean("is_archived"));
    }
    private static final String SELECT = "SELECT s.id,s.title,s.genre,s.length,s.album_id,a.name AS album_name,s.is_archived FROM songs s JOIN albums a ON s.album_id=a.id ";

    @Override
    public List<Song> findAllActive() {
        return querySongs(SELECT + "WHERE s.is_archived=0 ORDER BY s.id", null);
    }

    @Override
    public List<Song> findAllArchived() {
        return querySongs(SELECT + "WHERE s.is_archived=1 ORDER BY s.id", null);
    }

    @Override
    public List<Song> searchByTitle(String keyword) {
        return querySongs(SELECT + "WHERE s.is_archived=0 AND s.title LIKE ? ORDER BY s.id", keyword);
    }

    @Override
    public Song findById(int id) {
        String sql = SELECT + "WHERE s.id=? AND s.is_archived=0";
        try (Connection c = db.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? readSong(r) : null;
            }
        } catch (SQLException e) {
            System.err.println("Song repository lookup error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean save(Song s) {
        return write("INSERT INTO songs(title,genre,length,album_id) VALUES(?,?,?,?)", s, false);
    }

    @Override
    public boolean update(Song s) {
        return write("UPDATE songs SET title=?,genre=?,length=?,album_id=? WHERE id=? AND is_archived=0", s, true);
    }

    private boolean write(String sql, Song s, boolean update) {
        try (Connection c = db.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, s.getTitle());
            p.setString(2, s.getGenre());
            p.setString(3, s.getLength());
            p.setInt(4, s.getAlbumId());
            if (update) p.setInt(5, s.getId());
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Song repository write error: " + e.getMessage());
            return false;
        }
    }

    private boolean changeState(String sql, int id) {
        try (Connection c = db.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Song repository state error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        return changeState("DELETE FROM songs WHERE id=?", id);
    }

    @Override
    public boolean archiveById(int id) {
        return changeState("UPDATE songs SET is_archived=1 WHERE id=? AND is_archived=0", id);
    }

    @Override
    public boolean restoreById(int id) {
        return changeState("UPDATE songs SET is_archived=0 WHERE id=? AND is_archived=1", id);
    }
}
