package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.*;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.repository.*;
import com.joysistvi.recordingapp.service.*;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        DbConnection db=new DbConnection();
        Scanner scanner=new Scanner(System.in);

        ArtistRepository artistRepository=new ArtistRepositoryImpl(db);
        ArtistService artistService=new ArtistServiceImpl(artistRepository);
        ArtistView artistView=new ArtistView(artistService,scanner);

        AlbumRepository albumRepository=new AlbumRepositoryImpl(db);
        AlbumService albumService=new AlbumServiceImpl(albumRepository,artistRepository);
        AlbumView albumView=new AlbumView(albumService,scanner);

        SongRepository songRepository=new SongRepositoryImpl(db);
        SongService songService=new SongServiceImpl(songRepository,albumRepository);
        SongView songView=new SongView(songService,scanner);

        while(true) {
            System.out.println("\n=== RECORDING STUDIO ===\n1. Artist Management\n2. Album Management\n3. Song Management\n0. Exit");
            System.out.print("Choose an option: ");
            String input=scanner.nextLine().trim();
            switch(input) {
                case "1": artistView.handleMenu(); break;
                case "2": albumView.handleMenu(); break;
                case "3": songView.handleMenu(); break;
                case "0": System.out.println("Goodbye."); scanner.close(); return;
                default: System.out.println("Invalid option. Please choose 0-3.");
            }
        }
    }
}
