package spotifum.model;

import java.io.Serializable;
import java.util.List;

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
    public List<String> play(User user) {
        this.incrementPlayCount();
        this.getArtist().incrementStreamCount();
        StringBuilder sb = new StringBuilder();
        sb.append("Playing (Explicit): ").append(getTitle()).append("\n");
        sb.append("Artist: ").append(getArtist().getName()).append("\n");
        sb.append("Lyrics: ").append(getLyrics()).append("\n");
        sb.append("Music Notation: ").append(getMusicNotation()).append("\n");
        sb.append("Duration: ").append(getDuration()).append("\n");

        Stream stream = user.generateStream(this);
        user.addStream(stream);

        return List.of(sb.toString());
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
