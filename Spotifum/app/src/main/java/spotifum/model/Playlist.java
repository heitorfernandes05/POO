package spotifum.model;

import java.io.Serial;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.io.Serializable;

public abstract class Playlist implements Playable, MusicCollection, Serializable {

    public enum PlaylistPrivacy {
        PUBLIC,
        PRIVATE
    }

    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private User user;
    private PlaylistPrivacy privacy;
    private LinkedHashMap<Integer, Song> songs;
    private int songCount;
    private int totalDuration;


    public Playlist() {
        this.id = 0;
        this.name = "";
        this.user = new User();
        this.privacy = null;
        this.songs = new LinkedHashMap<>();
        this.songCount = 0;
        this.totalDuration = 0;
    }

    public Playlist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.privacy = privacy;
        this.songs = songs;
        this.songCount = songs.size();
        this.totalDuration = calculateTotalDuration(songs);
    }

    public Playlist(Playlist playlist) {
        this.id = playlist.id;
        this.name = playlist.name;
        this.user = playlist.user;
        this.privacy = playlist.privacy;
        this.songs = new LinkedHashMap<>(playlist.songs);
        this.songCount = playlist.songCount;
        this.totalDuration = playlist.totalDuration;
    }

    private int calculateTotalDuration(LinkedHashMap<Integer, Song> songs) {
        int totalDuration = 0;
        for (Song song : songs.values()) {
            totalDuration += song.getDurationSeconds();
        }
        return totalDuration;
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

    public String privacyToString() {
        return privacy == PlaylistPrivacy.PUBLIC ? "Pública" : "Privada";
    }

    public LinkedHashMap<Integer, Song> getSongs() {
        return songs;
    }

    public void setSongs(LinkedHashMap<Integer, Song> songs) {
        this.songs = songs;
        this.songCount = songs.size();
        this.totalDuration = calculateTotalDuration(songs);
    }

    public StringBuilder getPlaylistDetails(){
        StringBuilder sb = new StringBuilder();
        sb.append("- Nome: ").append(getName()).append(" (ID: ").append(getId()).append(")\n");
        sb.append("  Criador: ").append(getUser().getUsername()).append("\n");
        sb.append("  Privacidade: ").append(getPrivacy()).append("\n");
        sb.append("  Número de músicas: ").append(getSongCount()).append("\n");
        sb.append("  Duração total: ").append(getTotalDuration()).append(" segundos\n");
        return sb;
    }

    public abstract List<String> play(User user);

    public void addSong(Song song) {
        if (song != null) {
            getSongs().put(song.getId(), song);
            setSongCount(getSongs().size());
            setTotalDuration(getSongs().values().stream()
                .mapToInt(Song::getDurationSeconds)
                .sum());
        }
    }

    public void removeSong(int id) {
        Song removedSong = getSongs().remove(id);
        if (removedSong != null) {
            setSongCount(getSongs().size());
            setTotalDuration(getSongs().values().stream()
                .mapToInt(Song::getDurationSeconds)
                .sum());
        }
    }

    public Song getSong(int id) {
        return getSongs().get(id);
    }

    public int getSongCount() {
        return songCount;
    }
    

    public int getTotalDuration() {
        return totalDuration;
    }

    public void setSongCount(int songCount) {
        // Atualiza o número de músicas
        this.songCount = songCount;
    }

    public void setTotalDuration(int totalDuration) {
        // Atualiza a duração total
        this.totalDuration = totalDuration;
    }

    public List<String> displayAllSongs() {
        List<String> songsDescriptions = new ArrayList<>();
        for (Song song : getSongs().values()) {
            songsDescriptions.add(song.getDescription());
        }
        return songsDescriptions;
    }

    public abstract String getDescription();

    @Override
    public String toString() {
        return "Playlist{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", user=" + user +
                ", privacy=" + privacy +
                ", songs=" + songs +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Playlist)) return false;

        Playlist playlist = (Playlist) o;

        if (id != playlist.id) return false;
        if (!name.equals(playlist.name)) return false;
        if (!user.equals(playlist.user)) return false;
        if (privacy != playlist.privacy) return false;
        return songs.equals(playlist.songs);
    }

    @Override
    public abstract Playlist clone();
}
