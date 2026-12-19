package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

public class SongView {
    private final SongService service;
    private final Scanner scanner;
    public SongView(SongService service, Scanner scanner) { this.service=service; this.scanner=scanner; }
    public void handleMenu() {
        while(true) {
            System.out.println("\n=== SONG MANAGEMENT ===\n1. View Active Songs\n2. Create Song\n3. Update Song\n4. Search Songs\n5. Archive Song\n6. Restore Song\n7. Delete Song\n0. Back");
            int choice=readInt("Choose an option: ");
            switch(choice) {
                case 1: displayAllSongs(); pause(); break;
                case 2: promptCreateSong(); pause(); break;
                case 3: promptUpdateSong(); pause(); break;
                case 4: promptSearchSongs(); pause(); break;
                case 5: promptArchiveSong(); pause(); break;
                case 6: promptRestoreSong(); pause(); break;
                case 7: promptDeleteSong(); pause(); break;
                case 0: return;
                default: System.out.println("Invalid option.");
            }
        }
    }
    public void displayAllSongs(){printSongs("Active Songs",service.getAllActiveSongs(),"No active songs found.");}
    public void displayArchivedSongs(){printSongs("Archived Songs",service.getAllArchivedSongs(),"No archived songs found.");}
    public void promptCreateSong(){
        System.out.println("\n=== CREATE SONG ===");
        String title=readText("Title: "), genre=readText("Genre: "), length=readText("Length (e.g. 3:45): ");
        int albumId=readInt("Album ID: ");
        report(service.createSong(title,genre,length,albumId),"Song created successfully.","Could not create song.");
    }
    public void promptUpdateSong(){
        displayAllSongs(); int id=readInt("Song ID to update: "); Song current=service.getSongById(id);
        if(current==null){System.out.println("Active song not found.");return;}
        String title=readOptional("Title",current.getTitle()), genre=readOptional("Genre",current.getGenre()), length=readOptional("Length",current.getLength());
        int albumId=readOptionalInt("Album ID",current.getAlbumId());
        report(service.updateSong(id,title,genre,length,albumId),"Song updated.","Could not update song.");
    }
    public void promptDeleteSong(){displayAllSongs();int id=readInt("Song ID to delete: ");report(service.deleteSong(id),"Song deleted.","Could not delete song.");}
    public void promptArchiveSong(){displayAllSongs();int id=readInt("Song ID to archive: ");report(service.archiveSong(id),"Song archived.","Could not archive song.");}
    public void promptRestoreSong(){List<Song> archived=service.getAllArchivedSongs();printSongs("Archived Songs",archived,"No archived songs found.");if(archived.isEmpty())return;int id=readInt("Song ID to restore: ");report(service.restoreSong(id),"Song restored.","Could not restore song.");}
    public void promptSearchSongs(){System.out.print("Search title: ");String keyword=scanner.nextLine();printSongs("Search Results",service.searchSongs(keyword),"No matching songs found.");}
    private void printSongs(String heading,List<Song> rows,String empty){
        System.out.println("\n--- "+heading+" ---");
        System.out.printf("%-5s %-26s %-18s %-10s %-26s%n","ID","TITLE","GENRE","LENGTH","ALBUM");
        if(rows==null||rows.isEmpty()){System.out.println(empty);return;}
        for(Song s:rows)System.out.printf("%-5d %-26s %-18s %-10s %-26s%n",s.getId(),clip(s.getTitle()),clip(s.getGenre()),clip(s.getLength()),clip(s.getAlbumName()));
    }
    private String clip(String v){if(v==null)return "";return v.length()>24?v.substring(0,21)+"...":v;}
    private String readText(String prompt){System.out.print(prompt);return scanner.nextLine();}
    private String readOptional(String label,String current){System.out.print(label+" ["+current+"] (Enter keeps current): ");String v=scanner.nextLine().trim();return v.isEmpty()?current:v;}
    private int readOptionalInt(String label,int current){while(true){System.out.print(label+" ["+current+"] (Enter keeps current): ");String v=scanner.nextLine().trim();if(v.isEmpty())return current;try{return Integer.parseInt(v);}catch(NumberFormatException e){System.out.println("Enter a valid number.");}}}
    private int readInt(String prompt){while(true){System.out.print(prompt);try{return Integer.parseInt(scanner.nextLine().trim());}catch(NumberFormatException e){System.out.println("Enter a valid number.");}}}
    private void pause(){System.out.print("Press Enter to continue...");scanner.nextLine();}
    private void report(boolean ok,String yes,String no){System.out.println(ok?yes:no);}
}
