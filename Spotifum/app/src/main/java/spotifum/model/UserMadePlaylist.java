package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class UserMadePlaylist extends Playlist implements Serializable {
    private static final long serialVersionUID = 1L;
    public UserMadePlaylist() {
        super();
    }

    public UserMadePlaylist(UserMadePlaylist playlist) {
        super(playlist);
    }

    public UserMadePlaylist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs) {
        super(id, name, user, privacy, songs);
    }
    
    public String getDescription() {
        return String.format("Id: %d\nTítulo: %s\nUsername: %s\nPrivacidade: %s\n", 
            getId(), getName(), getUser().getUsername(), privacyToString());
    }
    
    public List<String> play(User user) {
        List<String> playlistString = new ArrayList<>();
        if (getSongs().isEmpty()) {
            playlistString.add("Nenhuma música disponível nesta playlist.");
            return playlistString;    
        }

        for (Song song : getSongs().values()) {
            List<String> songString = song.play(user);
            if (songString != null) {
                playlistString.addAll(songString);
            }
        }
        return playlistString;
    }

    @Override
    public String toString() {
        return "UserMadePlaylist{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", user=" + getUser().getName() +
                ", privacy=" + getPrivacy() +
                ", songs=" + getSongs().size() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        UserMadePlaylist that = (UserMadePlaylist) obj;
        return getId() == that.getId() && getName().equals(that.getName()) && getUser().equals(that.getUser()) && getPrivacy() == that.getPrivacy();
    }

    @Override
    public UserMadePlaylist clone() {
        return new UserMadePlaylist(this);
    }
}
