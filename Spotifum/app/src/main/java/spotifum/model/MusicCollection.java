package spotifum.model;

import java.util.List;

public interface MusicCollection {
    void addSong(Song song);
    void removeSong(int id);
    Song getSong(int id);
    List<String> displayAllSongs();
    int getSongCount();
    int getTotalDuration();
}
