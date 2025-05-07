package spotifum.model;

import java.util.HashMap;
import java.util.LinkedHashMap;

public abstract class Playlist implements Playable, MusicCollection {

    public enum PlaylistPrivacy {
        PUBLIC,
        PRIVATE
    }

    private int id;
    private String name;
    private User user;
    private PlaylistPrivacy privacy;
    private LinkedHashMap<Integer, Song> songs;


    public Playlist() {
        this.id = 0;
        this.name = "";
        this.user = new User();
        this.privacy = null;
        this.songs = new LinkedHashMap<>();
    }

    public Playlist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.privacy = privacy;
        this.songs = songs;
    }

    public Playlist(Playlist playlist) {
        this.id = playlist.id;
        this.name = playlist.name;
        this.user = playlist.user;
        this.privacy = playlist.privacy;
        this.songs = new LinkedHashMap<>(playlist.songs);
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public PlaylistPrivacy getPrivacy() {
        return privacy;
    }

    public void setPrivacy(PlaylistPrivacy privacy) {
        this.privacy = privacy;
    }

    public LinkedHashMap<Integer, Song> getSongs() {
        return songs;
    }

    public void setSongs(LinkedHashMap<Integer, Song> songs) {
        this.songs = songs;
    }

    
}
