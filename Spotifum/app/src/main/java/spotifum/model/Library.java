package spotifum.model;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class Library implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String username;
    private List<Album> albums;
    private List<UserMadePlaylist> userPlaylists;
    private List<AutomaticallyGeneratedPlaylist> autoPlaylists;
    
    public Library() {
        this.id = 0;
        this.username = "";
        this.albums = new ArrayList<>();
        this.userPlaylists = new ArrayList<>();
        this.autoPlaylists = new ArrayList<>();
    }

    public Library(int id, String username, List<Album> albums, List<UserMadePlaylist> userPlaylists, List<AutomaticallyGeneratedPlaylist> autoPlaylists) {
        this.id = id;
        this.username = username;
        this.albums = albums;
        this.userPlaylists = userPlaylists;
        this.autoPlaylists = autoPlaylists;
    }

    public Library(Library library) {
        this.id = library.id;
        this.username = library.username;
        this.albums = library.albums;
        this.userPlaylists = library.userPlaylists;
        this.autoPlaylists = library.autoPlaylists;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }

    public List<UserMadePlaylist> getUserPlaylists() {
        return userPlaylists;
    }

    public void setUserPlaylists(List<UserMadePlaylist> userPlaylists) {
        this.userPlaylists = userPlaylists;
    }

    public List<AutomaticallyGeneratedPlaylist> getAutoPlaylists() {
        return autoPlaylists;
    }

    public void setAutoPlaylists(List<AutomaticallyGeneratedPlaylist> autoPlaylists) {
        this.autoPlaylists = autoPlaylists;
    }

    public Album getAlbumById(int id) {
        for (Album album : albums) {
            if (album.getId() == id) {
                return album;
            }
        }
        return null;
    }

    public UserMadePlaylist getUserPlaylistById(int id) {
        for (UserMadePlaylist playlist : userPlaylists) {
            if (playlist.getId() == id) {
                return playlist;
            }
        }
        return null;
    }

    public void addAlbum(Album album) {
        this.albums.add(album);
    }

    public void addUserPlaylist(UserMadePlaylist playlist) {
        this.userPlaylists.add(playlist);
    }

    public void addAutoPlaylist(AutomaticallyGeneratedPlaylist playlist) {
        this.autoPlaylists.add(playlist);
    }

    public void removeAlbum(Album album) {
        this.albums.remove(album);
    }

    public void removeUserPlaylist(UserMadePlaylist playlist) {
        this.userPlaylists.remove(playlist);
    }

    public void removeAutoPlaylist(AutomaticallyGeneratedPlaylist playlist) {
        this.autoPlaylists.remove(playlist);
    }

    public void clear() {
        this.albums.clear();
        this.userPlaylists.clear();
        this.autoPlaylists.clear();
    }

    public boolean isEmpty() {
        return this.albums.isEmpty() && this.userPlaylists.isEmpty() && this.autoPlaylists.isEmpty();
    }

    public void addOrReplaceAutoPlaylist(AutomaticallyGeneratedPlaylist playlist) {
    if (playlist.getPlaylistType() == AutomaticallyGeneratedPlaylist.PlaylistType.MAX_TIME_PREFERENCES_SONGS ||
        playlist.getPlaylistType() == AutomaticallyGeneratedPlaylist.PlaylistType.MAX_TIME_GENRE_SONGS) {
        // Remove só se for do mesmo tipo E mesma duração total
        this.autoPlaylists.removeIf(p -> 
            p.getPlaylistType() == playlist.getPlaylistType() &&
            p.getTotalDuration() == playlist.getTotalDuration()
        );
    } else {
        // Remove qualquer do mesmo tipo
        this.autoPlaylists.removeIf(p -> p.getPlaylistType() == playlist.getPlaylistType());
    }
    this.autoPlaylists.add(playlist);
}

    @Override
    public String toString() {
        return "Library{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", albums=" + albums +
                ", userPlaylists=" + userPlaylists +
                ", autoPlaylists=" + autoPlaylists +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Library)) return false;

        Library library = (Library) o;

        if (id != library.id) return false;
        if (!username.equals(library.username)) return false;
        if (!albums.equals(library.albums)) return false;
        if (!userPlaylists.equals(library.userPlaylists)) return false;
        return autoPlaylists.equals(library.autoPlaylists);
    }

    @Override
    public Library clone() {
        return new Library(this.id, this.username, this.albums, this.userPlaylists, this.autoPlaylists);
    }
}
