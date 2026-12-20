package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.model.Artist;

import java.util.List;

public interface AlbumRepository {
    List<Album> findAllActive();
    List<Album> findAllArchived();
    boolean save(Album album);
    boolean update(Album album);
    boolean deleteById(int id);
    boolean archiveById(int id);
    boolean restoreById(int id);
    List<Album> searchByName(String keyword);
    Album findById(int id);

}