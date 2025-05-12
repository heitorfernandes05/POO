package spotifum.model;

public interface MusicCollection {
    void addSong(Song song);
    void removeSong(int id);
    Song getSong(int id);
    void displayAllSongs();
    int getSongCount();
    int getTotalDuration();
}
