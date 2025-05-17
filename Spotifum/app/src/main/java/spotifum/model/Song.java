package spotifum.model;

import java.io.Serializable;
import java.util.List;


public class Song implements Playable, Serializable {

    public enum Genre {
        POP, ROCK, JAZZ, CLASSICAL, HIP_HOP, COUNTRY, ELECTRONIC, REGGAE, BLUES, FOLK
    }

    private static final long serialVersionUID = 1L;
    private int id;
    private String albumTitle;
    private String title;
    private Artist artist;
    private String publisher;
    private String lyrics;
    private String musicNotation;
    private Genre genre;
    private int durationSeconds;
    private int playCount;

    public Song() {
        this.id = 0;
        this.albumTitle = "";
        this.title = "";
        this.artist = new Artist();
        this.publisher = "";
        this.lyrics = "";
        this.musicNotation = "";
        this.genre = null;
        this.durationSeconds = 0;
        this.playCount = 0;
    }

    public Song(int id, String albumTitle, String title, Artist artist, String publisher, String lyrics, String musicNotation, Genre genre,
        int durationSeconds, int playCount) {
        this.id = id;
        this.albumTitle = albumTitle;
        this.title = title;
        this.artist = artist;
        this.publisher = publisher;
        this.lyrics = lyrics;
        this.musicNotation = musicNotation;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
        this.playCount = playCount;
    }

    public Song(Song song) {
        this.id = song.id;
        this.albumTitle = song.albumTitle;
        this.title = song.title;
        this.artist = song.artist;
        this.publisher = song.publisher;
        this.lyrics = song.lyrics;
        this.musicNotation = song.musicNotation;
        this.genre = song.genre;
        this.durationSeconds = song.durationSeconds;
        this.playCount = song.playCount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAlbumTitle() {
        return albumTitle;
    }

    public void setAlbumTitle(String albumTitle) {
        this.albumTitle = albumTitle;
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

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public String getMusicNotation() {
        return musicNotation;
    }

    public void setMusicNotation(String musicNotation) {
        this.musicNotation = musicNotation;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public int getPlayCount() {
        return playCount;
    }

    public void setPlayCount(int playCount) {
        this.playCount = playCount;
    }

    public void incrementPlayCount() {
        playCount++;
    }

    public String getDuration() {
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public boolean isExplicit() {
        return false;
    }

    public boolean hasMultimedia() {
        return false;
    }

    public List<String> play(User user) {
        this.incrementPlayCount();
        artist.incrementStreamCount();
        StringBuilder sb = new StringBuilder();
        sb.append("Playing: ").append(title).append("\n");
        sb.append("Artist: ").append(artist.getName()).append("\n");
        sb.append("Lyrics: ").append(lyrics).append("\n");
        sb.append("Music Notation: ").append(musicNotation).append("\n");
        sb.append("Duration: ").append(getDuration()).append("\n");

        
        Stream newStream = user.generateStream(this);
        user.addStream(newStream);
        user.addPoints();

        return List.of(sb.toString());
    }

    public String getDescription() {
        return String.format("%d: %s – %s, %s (%s, %s)", id, title, artist.getName(),  albumTitle, genreToString(genre), getDuration());
    }

    public static Genre stringToGenre(String genreString) {
        switch (genreString.toUpperCase()) {
            case "POP":
            return Genre.POP;
            case "ROCK":
            return Genre.ROCK;
            case "HIP_HOP":
            return Genre.HIP_HOP;
            case "JAZZ":
            return Genre.JAZZ;
            case "CLASSICAL":
            return Genre.CLASSICAL;
            case "COUNTRY":
            return Genre.COUNTRY;
            case "ELECTRONIC":
            return Genre.ELECTRONIC;
            case "REGGAE":
            return Genre.REGGAE;
            case "BLUES":
            return Genre.BLUES;
            case "FOLK":
            return Genre.FOLK;
            default:
            throw new IllegalArgumentException("Unknown genre: " + genreString);
        }
    }

    public static String genreToString(Genre genre) {
        if (genre == null) {
            return "Unknown";
        }
        switch (genre) {
            case POP:
                return "Pop";
            case ROCK:
                return "Rock";
            case JAZZ:
                return "Jazz";
            case CLASSICAL:
                return "Classical";
            case HIP_HOP:
                return "Hip Hop";
            case COUNTRY:
                return "Country";
            case ELECTRONIC:
                return "Electronic";
            case REGGAE:
                return "Reggae";
            case BLUES:
                return "Blues";
            case FOLK:
                return "Folk";
            default:
                throw new IllegalArgumentException("Unknown genre: " + genre);
        }
    }

    @Override
    public String toString() {
        return String.format(
            "Song[id=%d, albumTitle=%s,title=%s, artist=%s, publisher=%s, lyrics=%s, musicNotation=%s, genre=%s, durationSeconds=%d, explicit=%s, multimedia=%s, playCount=%d]",
            id, albumTitle, title, artist.getName(), publisher, lyrics, musicNotation, genre, durationSeconds, isExplicit(), hasMultimedia(), playCount);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Song song = (Song) obj;
        return id == song.id && durationSeconds == song.durationSeconds && playCount == song.playCount &&
            title.equals(song.title) && artist.equals(song.artist) && publisher.equals(song.publisher) &&
            lyrics.equals(song.lyrics) && musicNotation.equals(song.musicNotation) && genre == song.genre;
    }

    @Override
    public Song clone() {
        return new Song(this.id, this.albumTitle, this.title, this.artist.clone(), this.publisher, this.lyrics, this.musicNotation,
            this.genre, this.durationSeconds, this.playCount);
    }
}
