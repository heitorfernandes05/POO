package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Library implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String username;
    private List<Album> albums;
    private List<UserMadePlaylist> userPlaylists;
    private List<AutomaticallyGeneratedPlaylist> autoPlaylists;
    
    public Library() {
        this.albums = new ArrayList<>();
        this.userPlaylists = new ArrayList<>();
        this.autoPlaylists = new ArrayList<>();
    }

    public Library(List<Album> albums, List<UserMadePlaylist> userPlaylists, List<AutomaticallyGeneratedPlaylist> autoPlaylists) {
        this.albums = albums;
        this.userPlaylists = userPlaylists;
        this.autoPlaylists = autoPlaylists;
    }

    public Library(Library library) {
        this.albums = library.albums;
        this.userPlaylists = library.userPlaylists;
        this.autoPlaylists = library.autoPlaylists;
    }

    public List<Album> getAlbums() {
        return new ArrayList<>(albums);
    }

    public void setAlbums(List<Album> albums) {
        this.albums = new ArrayList<>(albums);
    }

    public List<UserMadePlaylist> getUserPlaylists() {
        return new ArrayList<>(userPlaylists);
    }

    public void setUserPlaylists(List<UserMadePlaylist> userPlaylists) {
        this.userPlaylists = new ArrayList<>(userPlaylists);
    }

    public List<AutomaticallyGeneratedPlaylist> getAutoPlaylists() {
        return new ArrayList<>(autoPlaylists);
    }

    public void setAutoPlaylists(List<AutomaticallyGeneratedPlaylist> autoPlaylists) {
        this.autoPlaylists = new ArrayList<>(autoPlaylists);
    }

    public Album getAlbumById(int id) {
        for (Album album : albums) {
            if (album.getId() == id) {
                return album.clone();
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
                "albums= " + albums +
                ", userPlaylists= " + userPlaylists +
                ", autoPlaylists= " + autoPlaylists +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Library)) return false;

        Library library = (Library) o;

        if (!albums.equals(library.albums)) return false;
        if (!userPlaylists.equals(library.userPlaylists)) return false;
        return autoPlaylists.equals(library.autoPlaylists);
    }

    @Override
    public Library clone() {
        List<Album> clonedAlbums = new ArrayList<>();
        for (Album album : this.albums) {
            clonedAlbums.add(album.clone());
        }
        List<UserMadePlaylist> clonedUserPlaylists = new ArrayList<>();
        for (UserMadePlaylist playlist : this.userPlaylists) {
            clonedUserPlaylists.add(playlist.clone());
        }
        List<AutomaticallyGeneratedPlaylist> clonedAutoPlaylists = new ArrayList<>();
        for (AutomaticallyGeneratedPlaylist playlist : this.autoPlaylists) {
            clonedAutoPlaylists.add(playlist.clone());
        }
        return new Library(clonedAlbums, clonedUserPlaylists, clonedAutoPlaylists);
    }
}
