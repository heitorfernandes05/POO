package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class Album implements Playable, MusicCollection, Serializable {
    private int id;
    private String title;
    private Artist artist;
    private String publisher;
    private int year;
    private LinkedHashMap<Integer, Song> songs;
    private static final long serialVersionUID = 1L;

    public Album() {
        this.id = 0;
        this.title = "";
        this.artist = new Artist();
        this.publisher = "";
        this.year = 0; 
        this.songs = new LinkedHashMap<>();
    }

    public Album(int id, String title, Artist artist, String publisher, int year) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.publisher = publisher;
        this.year = year;
        this.songs = new LinkedHashMap<>();
    }

    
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

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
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

    public LinkedHashMap<Integer, Song> getSongs() {
        return songs;
    }

    public void setSongs(LinkedHashMap<Integer, Song> songs) {
        this.songs = songs;
    }

    // Métodos para manipular músicas no álbum
    public void addSong(Song song) {
        this.songs.put(song.getId(), song);
    }

    public void removeSong(int id) {
        this.songs.remove(id);
    }

    public Song getSong(int id) {
        for (Song song : songs.values()) {
            if (song.getId() == id) {
                return song;
            }
        }
        return null; // Retorna null se a música não for encontrada
    }

    public List<String> play(User user) {
        if (songs.isEmpty()) {
            System.out.println("Album is empty.");
            return null;    
        }

        List<String> albumString = new ArrayList<>();
        albumString.add("Playing playlist: " + getTitle());
        for (Song song : getSongs().values()) {
            List<String> songString = song.play(user);
            if (songString != null) {
                albumString.addAll(songString);
            }
        }
        return albumString;
    }

    public int getSongCount() {
        return songs.size();
    }

    public int getTotalDuration() {
        return songs.values().stream()
                .mapToInt(Song::getDurationSeconds)
                .sum(); 
    }

    public String getDescription() {
        return String.format("ID: %d\nTítulo: %s\nArtista: %s\nEditora: %s\nAno: %d", 
            id, title, artist.getName(), publisher, year);
    }

    public void displayAllSongs() {
        System.out.println("ID: " + id);
        System.out.println("Album: " + title);
        System.out.println("Artist: " + artist.getName());
        System.out.println("Publisher: " + publisher);
        System.out.println("Year: " + year);
        System.out.println("Songs:");
        for (Song song : songs.values()) {
            System.out.println(song.getDescription());
        }
    }

    @Override
    public String toString() {
        return String.format("Album{id=%d, title='%s', artist=%s, publisher='%s', year=%d, songs=%s}", id, title, artist.getName(), publisher, year, songs);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Album album = (Album) obj;
        return id == album.id && year == album.year && title.equals(album.title) && artist.equals(album.artist) && publisher.equals(album.publisher);
    }


    @Override
    public Album clone() {
        Album clonedAlbum = new Album(this.id, this.title, this.artist, this.publisher, this.year);
        for (Song song : this.songs.values()) {
            clonedAlbum.addSong(song.clone());
        }
        return clonedAlbum;
    }
}
