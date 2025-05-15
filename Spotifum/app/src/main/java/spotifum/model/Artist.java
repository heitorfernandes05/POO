package spotifum.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import spotifum.service.Spotifum;

public class Artist implements Serializable {
    private int id;
    private String name;
    private int streamCount;
    private static final long serialVersionUID = 1L;

    public Artist() {
        this.id = 0;
        this.name = "";
        this.streamCount = 0;
    }

    public Artist(int id, String name, int streamCount) {
        this.id = id;
        this.name = name;
        this.streamCount = streamCount;
    }

    public Artist(Artist artist) {
        this.id = artist.id;
        this.name = artist.name;
        this.streamCount = artist.streamCount;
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

    public int getStreamCount() {
        return streamCount;
    }   

    public void setStreamCount(int streamCount) {
        this.streamCount = streamCount;
    }

    public void incrementStreamCount() {
        this.streamCount++;
    }

    public List<Song> getSongsFromSpotifum(HashMap<Integer, Song> songs) {
    // Filtra as músicas que pertencem a este artista
    return songs.values().stream()
            .filter(song -> song.getArtist().equals(this)) // Certifique-se de que Song tem o método getArtist()
            .collect(Collectors.toList());
    }
    
    @Override
    public String toString() {
        return String.format("Artist{id=%d, name='%s', streamCount=%d}", id, name, streamCount);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Artist artist = (Artist) obj;
        return id == artist.id && streamCount == artist.streamCount && name.equals(artist.name);
    }

    @Override
    public Artist clone() {
        return new Artist(this.id, this.name, this.streamCount);
    }
}
