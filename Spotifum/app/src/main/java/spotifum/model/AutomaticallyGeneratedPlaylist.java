package spotifum.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;


public class AutomaticallyGeneratedPlaylist extends Playlist implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum PlaylistType {
        FAVOURITE_SONGS,
        MAX_TIME_FAVOURITE_SONGS,
        MAX_TIME_GENRE_SONGS,
        EXPLICIT_FAVOURITE_SONGS
    }

    private PlaylistType playlistType;

    public AutomaticallyGeneratedPlaylist() {
        super();
        this.playlistType = null;
    }

    public AutomaticallyGeneratedPlaylist(AutomaticallyGeneratedPlaylist playlist) {
        super(playlist);
        this.playlistType = playlist.playlistType;
    }

    public AutomaticallyGeneratedPlaylist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs, PlaylistType playlistType) {
        super(id, name, user, privacy, songs);
        this.playlistType = playlistType;
    }

    public PlaylistType getPlaylistType() {
        return playlistType;
    }

    public void setPlaylistType(PlaylistType playlistType) {
        this.playlistType = playlistType;
    }

    public void addSong(Song song) {
        if (song != null) {
            getSongs().put(song.getId(), song);
        }
    }

    public void removeSong(int id) {
        getSongs().remove(id);
    }

    public Song getSong(int id) {
        return getSongs().get(id);
    }

    public int getSongCount() {
        return getSongs().size();
    }

    public int getTotalDuration() {
        int totalDuration = 0;
        for (Song song : getSongs().values()) {
            totalDuration += song.getDurationSeconds();
        }
        return totalDuration;
    }

    public void play(User user) {
        if (getSongs().isEmpty()) {
            System.out.println("Playlist is empty.");
            return;
        }
        System.out.println("Playing playlist: " + getName());
        for (Song song : getSongs().values()) {
            song.play(user);
        }
    }

    public void displayAllSongs() {
        System.out.println("Playlist: " + getName());
        System.out.println("Created by: " + getUser().getName());
        System.out.println("Privacy: " + getPrivacy());
        System.out.println("Songs:");
        for (Song song : getSongs().values()) {
            System.out.println(song.getDescription());
        }
    }

    public void generatePlaylist(HashMap<Integer, Song> allSongs, List<Stream> streams) {

        switch (playlistType) {
            case FAVOURITE_SONGS:
                
                break;
            case MAX_TIME_FAVOURITE_SONGS:
                // Logic to generate max time favourite songs playlist
                break;
            case MAX_TIME_GENRE_SONGS:
                // Logic to generate max time genre songs playlist
                break;
            case EXPLICIT_FAVOURITE_SONGS:
                // Logic to generate explicit favourite songs playlist
                break;
            default:
                System.out.println("Invalid playlist type.");
        }
    }

    public List<Song> generatePlaylistFavouriteSongs(HashMap<Integer, Song> allSongs, List<Stream> streams) {
        // Logic to generate favourite songs playlist
        for (Stream stream : streams) {
            Song song = stream.getSong();
            if (song != null && !getSongs().containsKey(song.getId())) {
                getSongs().put(song.getId(), song);
            }
        }
        
    }

    public void generatePlaylistMaxTimeFavouriteSongs(HashMap<Integer, Song> allSongs, int maxTime) {
        

    }

    public List<Artist> most 

    @Override
    public String toString() {
        return "AutomaticallyGeneratedPlaylist{" +
                "playlistType=" + playlistType +
                ", id=" + getId() +
                ", name='" + getName() + '\'' +
                ", user=" + getUser() +
                ", privacy=" + getPrivacy() +
                ", songs=" + getSongs() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof AutomaticallyGeneratedPlaylist)) return false;
        AutomaticallyGeneratedPlaylist that = (AutomaticallyGeneratedPlaylist) obj;
        return getId() == that.getId() &&
                getName().equals(that.getName()) &&
                getUser().equals(that.getUser()) &&
                getPrivacy() == that.getPrivacy() &&
                getSongs().equals(that.getSongs()) &&
                playlistType == that.playlistType;
    }

    @Override
    public AutomaticallyGeneratedPlaylist clone() {
        return new AutomaticallyGeneratedPlaylist(this);
    }
}
