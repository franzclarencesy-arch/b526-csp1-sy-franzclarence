package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {
    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        return findByArchived(false);
    }

    @Override
    public List<Playlist> findAllArchived() {
        return findByArchived(true);
    }

    private List<Playlist> findByArchived(boolean archived) {
        List<Playlist> playlists = new ArrayList<>();
        String query = "SELECT id, name, user_id, is_archived "
                + "FROM playlists WHERE is_archived = ? ORDER BY id ASC";
        try (Connection conn = dbConnection.connect(); PreparedStatement prep = conn.prepareStatement(query)) {
            prep.setBoolean(1, archived);
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapPlaylist(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findByArchived): " + e.getMessage());
        }
        return playlists;
    }

    @Override
    public boolean save(Playlist playlist) {
        String query = "INSERT INTO playlists (name, user_id, is_archived) VALUES (?, ?, 0)";
        try (Connection conn = dbConnection.connect(); PreparedStatement prep = conn.prepareStatement(query)) {
            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String query = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ?";
        try (Connection conn = dbConnection.connect(); PreparedStatement prep = conn.prepareStatement(query)) {
            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            prep.setInt(3, playlist.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        return executeById("DELETE FROM playlists WHERE id = ?", id);
    }

    @Override
    public boolean archiveById(int id) {
        return executeById("UPDATE playlists SET is_archived = 1 WHERE id = ?", id);
    }

    @Override
    public boolean restoreById(int id) {
        return executeById("UPDATE playlists SET is_archived = 0 WHERE id = ?", id);
    }

    private boolean executeById(String sql, int id) {
        try (Connection conn = dbConnection.connect(); PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (playlist update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        List<Playlist> playlists = new ArrayList<>();
        String query = "SELECT id, name, user_id, is_archived "
                + "FROM playlists WHERE is_archived = 0 AND name LIKE ? ORDER BY id ASC";
        try (Connection conn = dbConnection.connect(); PreparedStatement prep = conn.prepareStatement(query)) {
            prep.setString(1, "%" + keyword + "%");
            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapPlaylist(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (searchByName): " + e.getMessage());
        }
        return playlists;
    }

    private Playlist mapPlaylist(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("user_id"),
                rs.getBoolean("is_archived")
        );
    }
}
