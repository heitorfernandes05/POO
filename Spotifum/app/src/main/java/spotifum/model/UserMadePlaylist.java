package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class UserMadePlaylist extends Playlist implements Serializable {
    private static final long serialVersionUID = 1L;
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
    
    public List<String> play(User user){
        if (getSongs().isEmpty()) {
            System.out.println("Playlist is empty.");
            return null;
        }
        
        List<String> playlistString = new ArrayList<>();
        playlistString.add("Playing playlist: " + getName());
        for (Song song : getSongs().values()) {
            List<String> songString = song.play(user);
            if (songString != null) {
                playlistString.addAll(songString);
            }
        }
        return playlistString;
    }

    @Override
    public String toString() {
        return "UserMadePlaylist{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", user=" + getUser().getName() +
                ", privacy=" + getPrivacy() +
                ", songs=" + getSongs().size() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        UserMadePlaylist that = (UserMadePlaylist) obj;
        return getId() == that.getId() && getName().equals(that.getName()) && getUser().equals(that.getUser()) && getPrivacy() == that.getPrivacy();
    }

    @Override
    public UserMadePlaylist clone() {
        return new UserMadePlaylist(this);
    }
}
