package spotifum.model;

public class Song implements Playable {

    public enum Genre {
        POP, ROCK, JAZZ, CLASSICAL, HIP_HOP, COUNTRY, ELECTRONIC, REGGAE, BLUES, FOLK
    }

    private int id;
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
        this.title = "";
        this.artist = new Artist();
        this.publisher = "";
        this.lyrics = "";
        this.musicNotation = "";
        this.genre = null;
        this.durationSeconds = 0;
        this.playCount = 0;
    }

    public Song(int id, String title, Artist artist, String publisher, String lyrics, String musicNotation, Genre genre,
        int durationSeconds, int playCount) {
        this.id = id;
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
        this.playCount++;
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

    public void play(User user) {
        this.incrementPlayCount();
        artist.incrementStreamCount();
        System.out.println("Playing: " + title);
        System.out.println("Artist: " + artist.getName());
        System.out.println("Lyrics: " + lyrics);
        System.out.println("Music Notation: " + musicNotation);
        System.out.println("Duration: " + getDuration());

        try {
            Thread.sleep(durationSeconds * 1000L); // Convert to milliseconds
        } catch (InterruptedException e) {
            System.out.println("Playback interrupted.");
        }

        Stream newStream = user.generateStream(this);
        user.addStream(newStream);
    }

    public String getDescription() {
        return String.format("%d: %s – %s (%s, %s)", id, title, artist.getName(), genre, getDuration());
    }

    @Override
    public String toString() {
        return String.format(
            "Song[id=%d, title=%s, artist=%s, publisher=%s, lyrics=%s, musicNotation=%s, genre=%s, durationSeconds=%d, explicit=%s, multimedia=%s, playCount=%d]",
            id, title, artist.getName(), publisher, lyrics, musicNotation, genre, durationSeconds, isExplicit(), hasMultimedia(), playCount);
    }
}
