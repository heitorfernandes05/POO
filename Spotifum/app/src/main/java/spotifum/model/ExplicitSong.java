package spotifum.model;

public class ExplicitSong extends Song{

    public ExplicitSong() {
        super();
    }

    public ExplicitSong(int id, String title, Artist artist, String publisher, String lyrics, String musicNotation, String genre, int durationSeconds, int playCount) {
        super(id, title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount);
    }

    public ExplicitSong(ExplicitSong song) {
        super(song);
    }

    @Override
    public boolean isExplicit() {
        return true;
    }

    @Override
    public void play() {
        this.incrementPlayCount();
        this.getArtist().incrementStreamCount();
        System.out.println("Playing (Explicit): " + getTitle());
        System.out.println("Artist: " + getArtist());
        System.out.println("Lyrics: " + getLyrics());
        System.out.println("Music Notation: " + getMusicNotation());
        System.out.println("Duration: " + getDuration());
    }

    @Override
    public String getDescription() {
        return String.format("%d: %s – %s (%s, %s) (Explicit)", getId(), getTitle(), getArtist(), getGenre(), getDuration());
    }

}
