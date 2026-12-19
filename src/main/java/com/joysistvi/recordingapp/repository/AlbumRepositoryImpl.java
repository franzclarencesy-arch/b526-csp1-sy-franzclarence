package com.joysistvi.recordingapp.repository;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Album;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlbumRepositoryImpl implements AlbumRepository {
    private final DbConnection dbConnection;

    public AlbumRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Album> findAllActive() {
        List<Album> albums = new ArrayList<>();
        String query = "SELECT a.id,a.name,a.year,a.artist_id,ar.name AS artist_name,a.is_archived FROM albums a JOIN artists ar ON a.artist_id=ar.id WHERE a.is_archived = 0 ORDER BY a.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query);
             ResultSet rs = prep.executeQuery()) {

            while (rs.next()) {
                albums.add(new Album(
                        rs.getInt("id"),
                        rs.getString("name"), rs.getInt("year"), rs.getInt("artist_id"), rs.getString("artist_name"), rs.getBoolean("is_archived")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive): " + e.getMessage());
        }
        return albums;
    }

    @Override
    public List<Album> findAllArchived() {
        List<Album> albums = new ArrayList<>();
        String query = "SELECT a.id,a.name,a.year,a.artist_id,ar.name AS artist_name,a.is_archived FROM albums a JOIN artists ar ON a.artist_id=ar.id WHERE a.is_archived = 1 ORDER BY a.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query);
             ResultSet rs = prep.executeQuery()) {

            while (rs.next()) {
                albums.add(new Album(
                        rs.getInt("id"),
                        rs.getString("name"), rs.getInt("year"), rs.getInt("artist_id"), rs.getString("artist_name"), rs.getBoolean("is_archived")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived): " + e.getMessage());
        }
        return albums;
    }

    @Override
    public boolean save(Album albums) {
        String query = "INSERT INTO albums (name,year,artist_id) VALUES (?,?,?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, albums.getName());
            prep.setInt(2, albums.getYear()); prep.setInt(3, albums.getArtistId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Album albums) {
        String query = "UPDATE albums SET name = ?,year=?,artist_id=? WHERE id = ? AND is_archived=0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, albums.getName());
            prep.setInt(2, albums.getYear()); prep.setInt(3, albums.getArtistId()); prep.setInt(4, albums.getId());
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM albums WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (deleteById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String query = "UPDATE albums SET is_archived = 1 WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (archiveById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String query = "UPDATE albums SET is_archived = 0 WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);
            return prep.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (restoreById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Album> searchByName(String keyword) {
        List<Album> albums = new ArrayList<>();
        String query = "SELECT a.id,a.name,a.year,a.artist_id,ar.name AS artist_name,a.is_archived FROM albums a JOIN artists ar ON a.artist_id=ar.id WHERE a.is_archived=0 AND a.name LIKE ? ORDER BY a.id";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, "%" + keyword + "%");

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    albums.add(new Album(
                            rs.getInt("id"),
                            rs.getString("name"), rs.getInt("year"), rs.getInt("artist_id"), rs.getString("artist_name"), rs.getBoolean("is_archived")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (searchByName): " + e.getMessage());
        }
        return albums;
    }

    @Override
    public Album findById(int id) {

        String query = "SELECT a.id,a.name,a.year,a.artist_id,ar.name AS artist_name,a.is_archived FROM albums a JOIN artists ar ON a.artist_id=ar.id WHERE a.id=? AND a.is_archived=0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)){

            prep.setInt(1, id);


            try (ResultSet res = prep.executeQuery()) {
                if (res.next()) {
                    return new Album(res.getInt("id"),res.getString("name"),res.getInt("year"),res.getInt("artist_id"),res.getString("artist_name"),res.getBoolean("is_archived"));
                }
            }
        } catch (Exception e) {
            System.out.println("Repository Error(findyById): " + e.getMessage());
        }

        return null;
    }
}
