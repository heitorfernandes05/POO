package spotifum.model;

import java.util.HashMap;
import java.util.Map;

public class Album implements Playable {
    private int id; // Identificador único do álbum
    private String title; // Título do álbum
    private String artist; // Nome do artista
    private String publisher; // Nome da editora
    private int year; // Ano de lançamento do álbum
    private Map<Integer, Song> songs; // Músicas no álbum (id -> Song)

    // Construtor padrão
    public Album() {
        this.id = 0;
        this.title = "";
        this.artist = "";
        this.publisher = "";
        this.year = 0;
        this.songs = new HashMap<>();
    }

    // Construtor com parâmetros
    public Album(int id, String title, String artist, String publisher, int year) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.publisher = publisher;
        this.year = year;
        this.songs = new HashMap<>();
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Map<Integer, Song> getSongs() {
        return songs;
    }

    public void setSongs(Map<Integer, Song> songs) {
        this.songs = songs;
    }

    // Métodos para manipular músicas no álbum
    public void addSong(Song song) {
        this.songs.put(song.getId(), song);
    }

    public void removeSong(int songId) {
        this.songs.remove(songId);
    }

    @Override
    public void play() {
        System.out.println("Playing album: " + title);
        for (Song song : songs.values()) {
            song.play();
        }
    }

    public int getTotalDuration() {
        return songs.values().stream()
                .mapToInt(song -> Integer.parseInt(song.getDuration()))
                .sum();
    }

    @Override
    public String toString() {
        return "Album{id=" + id +
               ", title='" + title + '\'' +
               ", artist='" + artist + '\'' +
               ", publisher='" + publisher + '\'' +
               ", year=" + year +
               ", totalSongs=" + songs.size() + "}";
    }
}
