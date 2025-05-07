package spotifum.model;

import java.util.LinkedHashMap;

public class UserMadePlaylist extends Playlist {

    public UserMadePlaylist() {
        super();
    }

    public UserMadePlaylist(UserMadePlaylist playlist) {
        super(playlist);
    }

    public UserMadePlaylist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs) {
        super(id, name, user, privacy, songs);
    }


    public void addSong(Song song){
        if (song != null) {
            getSongs().put(song.getId(), song);
        }
    }

    public void removeSong(int id){
        getSongs().remove(id);
    }

    public Song getSong(int id){
        return getSongs().get(id);
    }

    public int getSongCount(){
        return getSongs().size();
    }

    public int getTotalDuration(){
        int totalDuration = 0;
        for (Song song : getSongs().values()) {
            totalDuration += song.getDurationSeconds();
        }
        return totalDuration;
    }
    
    public void displayAllSongs(){
        System.out.println("Playlist: " + getName());
        System.out.println("Created by: " + getUser().getName());
        System.out.println("Privacy: " + getPrivacy());
        System.out.println("Songs:");
        for (Song song : getSongs().values()) {
            System.out.println(song.getDescription());
        }
    }
    
    public  void play(User user){
        if (getSongs().isEmpty()) {
            System.out.println("Playlist is empty.");
            return;
        }
        System.out.println("Playing playlist: " + getName());
        for (Song song : getSongs().values()) {
            song.play(user);
        }
    }
}
