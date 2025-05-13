package spotifum.model;

import java.time.LocalDateTime;
import java.util.List;
import java.io.Serializable;

public class Stream implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Song song;
    private LocalDateTime timestamp;

    public Stream() {
        this.id = 0;
        this.song = new Song();
        this.timestamp = LocalDateTime.now();
    }

    public Stream(int id, Song song, LocalDateTime timestamp) {
        this.id = id;
        this.song = song;
        this.timestamp = timestamp;
    }

    public Stream(Stream stream) {
        this.id = stream.id;
        this.song = new Song(stream.song);
        this.timestamp = stream.timestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        this.song = song;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int generateId(List<Stream> streams) {
        int maxId = 0;
        for (Stream stream : streams) {
            if (stream.getId() > maxId) {
                maxId = stream.getId();
            }
        }
        return maxId + 1;
    }
    
    @Override
    public String toString() {
        return "Stream{" +
                "id=" + id +
                ", song=" + song +
                ", timestamp=" + timestamp +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stream)) return false;

        Stream stream = (Stream) o;

        if (id != stream.id) return false;
        if (!song.equals(stream.song)) return false;
        return timestamp.equals(stream.timestamp);
    }

    @Override
    public Stream clone() {
        return new Stream(this.id, this.song.clone(), this.timestamp);
    }

}
