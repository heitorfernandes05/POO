package spotifum.model;

import java.io.Serializable;
import java.util.List;

public class MultimediaSong extends Song implements Serializable{
    private static final long serialVersionUID = 1L;
    private String multimediaContent;

    public MultimediaSong() {
        super();
        this.multimediaContent = "";
    }

    public MultimediaSong(int id, String albumTitle, String title, Artist artist, String publisher, String lyrics, String musicNotation, Genre genre, int durationSeconds, int playCount, String multimediaContent) {
        super(id, albumTitle, title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount);
        this.multimediaContent = multimediaContent;
    }

    public MultimediaSong(MultimediaSong song) {
        super(song);
        this.multimediaContent = song.multimediaContent;
    }

    public String getMultimediaContent() {
        return multimediaContent;
    }

    public void setMultimediaContent(String multimediaContent) {
        this.multimediaContent = multimediaContent;
    }

    @Override
    public boolean hasMultimedia() {
        return true;
    }

    @Override
    public List<String> play(User user) {
        this.incrementPlayCount();
        this.getArtist().incrementStreamCount();
        StringBuilder sb = new StringBuilder();
        sb.append("Playing (Multimedia): ").append(getTitle()).append("\n");
        sb.append("Artist: ").append(getArtist().getName()).append("\n");
        sb.append("Lyrics: ").append(getLyrics()).append("\n");
        sb.append("Music Notation: ").append(getMusicNotation()).append("\n");
        sb.append("Duration: ").append(getDuration()).append("\n");
        sb.append("Multimedia Content: ").append(getMultimediaContent()).append("\n");

        Stream stream = user.generateStream(this);
        user.addStream(stream);

        return List.of(sb.toString());
    }

    @Override
    public String getDescription() {
        return String.format("%d: %s – %s, %s (%s, %s) (Multimedia)", getId(), getTitle(), getArtist().getName(), getAlbumTitle(), genreToString(getGenre()), getDuration());
    }

    @Override
    public String toString() {
        return String.format("MultimediaSong{id=%d, title='%s', artist=%s, publisher='%s', lyrics='%s', musicNotation='%s', genre=%s, durationSeconds=%d, playCount=%d, multimediaContent='%s'}", 
                getId(), getTitle(), getArtist(), getPublisher(), getLyrics(), getMusicNotation(), getGenre(), getDurationSeconds(), getPlayCount(), multimediaContent);
    }

    @Override
    public MultimediaSong clone() {
        return new MultimediaSong(this);
    }

}
