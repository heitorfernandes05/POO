package spotifum.model;

import java.io.Serializable;

public class ExplicitSong extends Song implements Serializable{
    private static final long serialVersionUID = 1L;
    public ExplicitSong() {
        super();
    }

    public ExplicitSong(int id, String albumTitle, String title, Artist artist, String publisher, String lyrics, String musicNotation, Genre genre, int durationSeconds, int playCount) {
        super(id, albumTitle, title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount);
    }

    public ExplicitSong(ExplicitSong song) {
        super(song);
    }

    @Override
    public boolean isExplicit() {
        return true;
    }

    @Override
    public void play(User user) {
        this.incrementPlayCount();
        this.getArtist().incrementStreamCount();
        System.out.println("Playing (Explicit): " + getTitle());
        System.out.println("Artist: " + getArtist());
        System.out.println("Lyrics: " + getLyrics());
        System.out.println("Music Notation: " + getMusicNotation());
        System.out.println("Duration: " + getDuration());

        Stream stream = user.generateStream(this);
        user.addStream(stream);
    }

    @Override
    public String getDescription() {
        return String.format("%d: %s – %s, %s (%s, %s) (Explicit)", getId(), getTitle(), getArtist().getName(), getAlbumTitle(), genreToString(getGenre()), getDuration());
    }

    @Override
    public String toString() {
        return String.format("ExplicitSong{id=%d, title='%s', artist=%s, publisher='%s', lyrics='%s', musicNotation='%s', genre=%s, durationSeconds=%d, playCount=%d}", 
                getId(), getTitle(), getArtist(), getPublisher(), getLyrics(), getMusicNotation(), getGenre(), getDurationSeconds(), getPlayCount());
    }

    @Override
    public ExplicitSong clone() {
        return new ExplicitSong(this);
    }
}
