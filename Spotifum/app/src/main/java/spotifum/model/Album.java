package spotifum.model;

import java.util.ArrayList;
import java.util.List;

public class Album implements Playable {
    private int id; // Identificador único do álbum
    private String title; // Título do álbum (alterado de "name" para "title")
    private String artist; // Nome do artista
    private String publisher; // Nome da editora
    private int year; // Ano de lançamento do álbum (adicionado)
    private List<Song> songs; // Lista de músicas no álbum

    // Construtor padrão
    public Album() {
        this.id = 0;
        this.title = "";
        this.artist = "";
        this.publisher = "";
        this.year = 0; // Ano inicializado como 0
        this.songs = new ArrayList<>();
    }

    // Construtor com parâmetros
    public Album(int id, String title, String artist, String publisher, int year) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.publisher = publisher;
        this.year = year;
        this.songs = new ArrayList<>();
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

    public List<Song> getSongs() {
        return songs;
    }

    public void setSongs(List<Song> songs) {
        this.songs = songs;
    }

    // Métodos para manipular músicas no álbum
    public void addSong(Song song) {
        this.songs.add(song);
    }

    public void removeSong(Song song) {
        this.songs.remove(song);
    }

    public void play() {
        System.out.println("Playing album: " + title);
        for (Song song : songs) {
            song.play(); // Chama o método play de cada música
        }
    }

    public int getTotalDuration() {
        return songs.stream().mapToInt(song -> Integer.parseInt(song.getDuration())).sum(); // Soma a duração de todas as músicas
    }

    @Override
    public String toString() {
        return "Album{id=" + id + ", title='" + title + "', artist='" + artist + "', publisher='" + publisher + "', year=" + year + ", totalSongs=" + songs.size() + "}";
    }
}