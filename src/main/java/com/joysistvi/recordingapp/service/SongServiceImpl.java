package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.SongRepository;
import java.util.ArrayList;
import java.util.List;

public class SongServiceImpl implements SongService {
    private final SongRepository songs;
    private final AlbumRepository albums;
    public SongServiceImpl(SongRepository songs, AlbumRepository albums) { this.songs=songs; this.albums=albums; }
    private boolean validText(String value, String label) {
        if(value==null || value.trim().isEmpty()) { System.out.println("Validation Error: " + label + " cannot be blank."); return false; }
        return true;
    }
    private boolean validAlbum(int albumId) {
        if(albumId<=0) { System.out.println("Validation Error: Album ID must be greater than 0."); return false; }
        if(albums.findById(albumId)==null) { System.out.println("Validation Error: Selected active album does not exist."); return false; }
        return true;
    }
    @Override
    public List<Song> getAllActiveSongs() {
        return songs.findAllActive();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        return songs.findAllArchived();
    }

    @Override
    public Song getSongById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return null;
        }
        return songs.findById(id);
    }

    @Override
    public boolean createSong(String title, String genre, String length, int albumId) {
        if (!validText(title, "Song title") || !validText(genre, "Genre") || !validText(length, "Length") || !validAlbum(albumId)) {
            return false;
        }
        return songs.save(new Song(title.trim(), genre.trim(), length.trim(), albumId));
    }

    @Override
    public boolean updateSong(int id, String title, String genre, String length, int albumId) {
        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        if (!validText(title, "Song title") || !validText(genre, "Genre") || !validText(length, "Length") || !validAlbum(albumId)) {
            return false;
        }
        Song s = new Song(title.trim(), genre.trim(), length.trim(), albumId);
        s.setId(id);
        return songs.update(s);
    }

    @Override
    public boolean deleteSong(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        return songs.deleteById(id);
    }

    @Override
    public boolean archiveSong(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        return songs.archiveById(id);
    }

    @Override
    public boolean restoreSong(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }
        return songs.restoreById(id);
    }

    @Override
    public List<Song> searchSongs(String keyword) {
        if (!validText(keyword, "Search keyword")) {
            return new ArrayList<>();
        }
        return songs.searchByTitle(keyword.trim());
    }
}
