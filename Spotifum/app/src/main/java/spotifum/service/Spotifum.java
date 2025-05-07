package spotifum.service;

import java.util.HashMap;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Playlist;
import spotifum.model.Song;
import spotifum.model.User;

public class Spotifum {
    private HashMap<String, User> users = new HashMap<>();
    private HashMap<Integer, Song> songs = new HashMap<>();
    private HashMap<Integer, Album> albums = new HashMap<>();
    private HashMap<Integer, Playlist> playlists = new HashMap<>();
    private HashMap<Integer, Artist> artists = new HashMap<>();
}
