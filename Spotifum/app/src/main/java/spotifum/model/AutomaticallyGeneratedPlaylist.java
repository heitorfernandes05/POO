package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;


public class AutomaticallyGeneratedPlaylist extends Playlist implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum PlaylistType {
        FAVOURITE_SONGS,
        MAX_TIME_PREFERENCES_SONGS,
        MAX_TIME_GENRE_SONGS,
        EXPLICIT_PREFERENCES_SONGS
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

    public List<String> play(User user) {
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

    public void displayAllSongs() {
        System.out.println("Playlist: " + getName());
        System.out.println("Created by: " + getUser().getName());
        System.out.println("Privacy: " + getPrivacy());
        System.out.println("Songs:");
        for (Song song : getSongs().values()) {
            System.out.println(song.getDescription());
        }
    }


    public AutomaticallyGeneratedPlaylist generatePlaylistFavouriteSongs(int id, User user, int averageMusicStreams) {
        List<Song> favouriteSongs = getUser().getFavoriteSongs(averageMusicStreams);
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        for (Song song : favouriteSongs) {
            songs.put(song.getId(), favouriteSongs.get(song.getId()));
            
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.FAVOURITE_SONGS);
        playlist.setName("Favourite Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);
        return playlist;

    }

    public AutomaticallyGeneratedPlaylist generatePlaylistMaxTimeFavouriteSongs(int id, User user, int averageMusicStreams, int maxTime) {
        List<Song> favouriteSongs = getUser().getFavoriteSongs(averageMusicStreams);
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        int currentTime = 0;
        for (Song song : favouriteSongs) {
            if (currentTime + song.getDurationSeconds() <= maxTime) {
            songs.put(song.getId(), favouriteSongs.get(song.getId()));
            currentTime += song.getDurationSeconds();
            } else {
            break;
            }
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.MAX_TIME_PREFERENCES_SONGS);
        playlist.setName((currentTime / 60) + " Minutes of Favourite Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
    }

    public AutomaticallyGeneratedPlaylist generatePlaylistMaxTimeGenreSongs(HashMap<Integer, Song> allSongs, int id, User user, int averageMusicStreams, int maxTime, Song.Genre genre) {
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        int currentTime = 0;
        List<Song> genreSongs = new ArrayList<>();
        for (Song song : allSongs.values()) {
            if (song.getGenre().equals(genre)) {
            genreSongs.add(song);
            }
        }
        java.util.Collections.shuffle(genreSongs);
        for (Song song : genreSongs) {
            if (currentTime + song.getDurationSeconds() <= maxTime) {
            songs.put(song.getId(), song);
            currentTime += song.getDurationSeconds();
            } else {
            break;
            }
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.MAX_TIME_GENRE_SONGS);
        playlist.setName("Max Time "  + Song.genreToString(genre) +  " Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
    }

    public AutomaticallyGeneratedPlaylist generatePlaylistExplicitFavouriteSongs(int id, User user, int averageMusicStreams) {
        List<Song> favouriteSongs = getUser().getFavoriteSongs(averageMusicStreams);
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        for (Song song : favouriteSongs) {
            if (song.isExplicit()) {
                songs.put(song.getId(), favouriteSongs.get(song.getId()));
            }
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.EXPLICIT_PREFERENCES_SONGS);
        playlist.setName("Explicit Favourite Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
    }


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
