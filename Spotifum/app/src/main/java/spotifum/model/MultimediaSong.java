package spotifum.model;

import java.io.Serializable;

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
    public void play(User user) {
        this.incrementPlayCount();
        this.getArtist().incrementStreamCount();
        System.out.println("Playing (Multimedia): " + getTitle());
        System.out.println("Artist: " + getArtist());
        System.out.println("Lyrics: " + getLyrics());
        System.out.println("Music Notation: " + getMusicNotation());
        System.out.println("Multimedia Content: " + getMultimediaContent());
        System.out.println("Duration: " + getDuration());

        Stream stream = user.generateStream(this);
        user.addStream(stream);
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
