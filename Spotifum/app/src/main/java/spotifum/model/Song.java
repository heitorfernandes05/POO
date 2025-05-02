package spotifum.model;

public class Song implements Playable {

    private int id;
    private String title;
    private String artist;
    private String publisher;
    private String lyrics;
    private String musicNotation;
    private String genre;
    private int durationSeconds;

    public Song() {
        this.id = 0;
        this.title = "";
        this.artist = "";
        this.publisher = "";
        this.lyrics = "";
        this.musicNotation = "";
        this.genre = "";
        this.durationSeconds = 0;
    }

    public Song(Int id, String title, String artist, String publisher, String lyrics, String musicNotation, String genre,
        int durationSeconds) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.publisher = publisher;
        this.lyrics = lyrics;
        this.musicNotation = musicNotation;
        this.genre = genre;
        this.durationSeconds = durationSeconds;
    }

    public Song(Song song) {
        this.id = song.id;
        this.title = song.title;
        this.artist = song.artist;
        this.publisher = song.publisher;
        this.lyrics = song.lyrics;
        this.musicNotation = song.musicNotation;
        this.genre = song.genre;
        this.durationSeconds = song.durationSeconds;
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

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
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

    public void play() {
        System.out.println("Playing: " + title);
        System.out.println("Artist: " + artist);
        System.out.println("Lyrics: " + lyrics);
        System.out.println("Music Notation: " + musicNotation);
        System.out.println("Duration: " + getDuration());
    }

    public String getDescription() {
        return String.format("%d: %s – %s (%s, %s)", id, title, artist, genre, getDuration());
    }

    @Override
    public String toString() {
        return String.format(
            "Song[id=%d, title=%s, artist=%s, publisher=%s, lyrics=%s, musicNotation=%s, genre=%s, durationSeconds=%d, explicit=%s, multimedia=%s]",
            id, title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, isExplicit(), hasMultimedia());
    }
}
