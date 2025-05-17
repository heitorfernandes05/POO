package spotifum.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import spotifum.service.Spotifum;


public class AutomaticallyGeneratedPlaylist extends Playlist implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum PlaylistType {
        FAVOURITE_SONGS,
        PREFERENCES_SONGS,
        MAX_TIME_PREFERENCES_SONGS,
        MAX_TIME_GENRE_SONGS,
        EXPLICIT_PREFERENCES_SONGS 
    }

    private int maxTime;
    private PlaylistType playlistType;

    public AutomaticallyGeneratedPlaylist() {
        super();
        this.playlistType = null;
    }

    public AutomaticallyGeneratedPlaylist(AutomaticallyGeneratedPlaylist playlist) {
        super(playlist);
        this.playlistType = playlist.playlistType;
    }

    public AutomaticallyGeneratedPlaylist(int id, String name, User user, PlaylistPrivacy privacy, LinkedHashMap<Integer, Song> songs, PlaylistType playlistType, int maxTime) {
        super(id, name, user, privacy, songs);
        this.playlistType = playlistType;
        this.maxTime = maxTime;
    }

    public PlaylistType getPlaylistType() {
        return playlistType;
    }

    public void setPlaylistType(PlaylistType playlistType) {
        this.playlistType = playlistType;
    }

    public void addSong(Song song) {
        if (song != null) {
            getSongs().put(song.getId(), song);
        }
    }

    public void removeSong(int id) {
        getSongs().remove(id);
    }

    public Song getSong(int id) {
        return getSongs().get(id);
    }

    public int getSongCount() {
        return getSongs().size();
    }

    public int getTotalDuration() {
        int totalDuration = 0;
        for (Song song : getSongs().values()) {
            totalDuration += song.getDurationSeconds();
        }
        return totalDuration;
    }

    public int getMaxTime() {
        return maxTime;
    }

    public void setMaxTime(int maxTime) {
        this.maxTime = maxTime;
    }

    public List<String> play(User user) {
        if (getSongs().isEmpty()) {
            System.out.println("Playlist is empty.");
            return null;    
        }

        List<String> playlistString = new ArrayList<>();
        playlistString.add("Playing playlist: " + getName());
        for (Song song : getSongs().values()) {
            List<String> songString = song.play(user);
            if (songString != null) {
                playlistString.addAll(songString);
            }
        }
        return playlistString;
    }

    public void displayAllSongs() {
        System.out.println("Playlist: " + getName());
        System.out.println("Created by: " + getUser().getName());
        System.out.println("Privacy: " + getPrivacy());
        System.out.println("Songs:");
        for (Song song : getSongs().values()) {
            System.out.println(song.getDescription());
        }
    }


    public AutomaticallyGeneratedPlaylist generatePlaylistFavouriteSongs(int id, User user, int averageMusicStreams) {
        List<Song> favouriteSongs = getUser().getFavoriteSongs(averageMusicStreams);
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        for (Song song : favouriteSongs) {
            songs.put(song.getId(), favouriteSongs.get(song.getId()));
            
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.FAVOURITE_SONGS);
        playlist.setName("Favourite Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);
        playlist.setMaxTime(averageMusicStreams);
        return playlist;

    }

    public AutomaticallyGeneratedPlaylist generatePlaylistSongsPreferences(int id, User user, HashMap<Integer, Song> songsMap) {
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        
        // Obtém os artistas favoritos e os géneros favoritos do utilizador
        List<Artist> favoriteArtists = user.getFavoriteArtists();
        List<Song.Genre> favoriteGenres = user.getFavoriteGenres();

        // Itera sobre os artistas favoritos
        for (Artist artist : favoriteArtists) {
            if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas

            // Obtém as músicas do artista usando o método getSongsFromSpotifum
            List<Song> artistSongs = artist.getSongsFromSpotifum(songsMap);
            if (artistSongs.isEmpty()) continue;

            // Itera sobre os géneros favoritos
            for (Song.Genre genre : favoriteGenres) {
                if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas

                // Filtra as músicas do artista pelo género atual
                List<Song> genreSongs = artistSongs.stream()
                    .filter(song -> song.getGenre() == genre)
                    .toList();

                // Adiciona no máximo 3 músicas deste género
                for (int i = 0; i < Math.min(3, genreSongs.size()); i++) {
                    Song song = genreSongs.get(i);
                    songs.put(song.getId(), song);

                    if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas
                }
            }

            // Verifica se já atingimos o limite de 27 músicas
            if (songs.size() >= 27) break;
        }

        // Cria a playlist automaticamente gerada
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.PREFERENCES_SONGS); 
        playlist.setName("Preferences Playlist");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
    }

    public AutomaticallyGeneratedPlaylist generatePlaylistMaxTimePreferencesSongs(int id, User user, int maxTime, HashMap<Integer, Song> songsMap) {
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        int currentTime = 0;
    
        // Obtém os artistas favoritos e os géneros favoritos do utilizador
        List<Artist> favoriteArtists = user.getFavoriteArtists();
        List<Song.Genre> favoriteGenres = user.getFavoriteGenres();
    
        // Itera sobre os artistas favoritos
        for (Artist artist : favoriteArtists) {
            if (currentTime >= maxTime) break; // Para se atingir o tempo máximo
    
            // Obtém as músicas do artista usando o método getSongsFromSpotifum
            List<Song> artistSongs = artist.getSongsFromSpotifum(songsMap);
            if (artistSongs.isEmpty()) continue;
    
            // Itera sobre os géneros favoritos
            for (Song.Genre genre : favoriteGenres) {
                if (currentTime >= maxTime) break; // Para se atingir o tempo máximo
    
                // Filtra as músicas do artista pelo género atual
                List<Song> genreSongs = artistSongs.stream()
                    .filter(song -> song.getGenre() == genre)
                    .toList();
    
                // Adiciona no máximo 3 músicas deste género
                for (int i = 0; i < Math.min(3, genreSongs.size()); i++) {
                    Song song = genreSongs.get(i);
                    if (currentTime + song.getDurationSeconds() > maxTime) break; // Verifica o limite de tempo
    
                    songs.put(song.getId(), song);
                    currentTime += song.getDurationSeconds();
    
                    if (currentTime >= maxTime) break; // Para se atingir o tempo máximo
                }
            }
    
            // Verifica se já atingimos o limite de 9 músicas
            if (songs.size() >= 9) break;
        }
    
        // Cria a playlist automaticamente gerada
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.MAX_TIME_PREFERENCES_SONGS);
        playlist.setName("Preferences Playlist - Max Time");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);
    
        return playlist;
    }

    public AutomaticallyGeneratedPlaylist generatePlaylistMaxTimeGenreSongs(HashMap<Integer, Song> allSongs, int id, User user, int averageMusicStreams, int maxTime, Song.Genre genre) {
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        int currentTime = 0;
        List<Song> genreSongs = new ArrayList<>();
        for (Song song : allSongs.values()) {
            if (song.getGenre().equals(genre)) {
            genreSongs.add(song);
            }
        }
        java.util.Collections.shuffle(genreSongs);
        for (Song song : genreSongs) {
            if (currentTime + song.getDurationSeconds() <= maxTime) {
            songs.put(song.getId(), song);
            currentTime += song.getDurationSeconds();
            } else {
            break;
            }
        }
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(PlaylistType.MAX_TIME_GENRE_SONGS);
        playlist.setName("Max Time "  + Song.genreToString(genre) +  " Songs");
        playlist.setUser(user);
        playlist.setPrivacy(PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
        
    }

    public AutomaticallyGeneratedPlaylist generatePlaylistExplicitPreferencesSongs(int id, User user, HashMap<Integer, Song> songsMap) {
        LinkedHashMap<Integer, Song> songs = new LinkedHashMap<>();
        
        // Obtém os artistas favoritos e os géneros favoritos do utilizador
        List<Artist> favoriteArtists = user.getFavoriteArtists();
        List<Song.Genre> favoriteGenres = user.getFavoriteGenres();

        // Itera sobre os artistas favoritos
        for (Artist artist : favoriteArtists) {
            if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas

            // Obtém as músicas do artista usando o método getSongsFromSpotifum
            List<Song> artistSongs = artist.getSongsFromSpotifum(songsMap);
            if (artistSongs.isEmpty()) continue;

            // Itera sobre os géneros favoritos
            for (Song.Genre genre : favoriteGenres) {
                if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas

                // Filtra as músicas do artista pelo género atual e verifica se são explícitas
                List<Song> genreSongs = artistSongs.stream()
                    .filter(song -> song.getGenre() == genre && song.isExplicit()) // Apenas músicas explícitas
                    .toList();

                // Adiciona no máximo 3 músicas deste género
                for (int i = 0; i < Math.min(3, genreSongs.size()); i++) {
                    Song song = genreSongs.get(i);
                    songs.put(song.getId(), song);

                    if (songs.size() >= 27) break; // Para se atingir o limite de 27 músicas
                }
            }

            // Verifica se já atingimos o limite de 27 músicas
            if (songs.size() >= 27) break;
        }

        // Cria a playlist automaticamente gerada
        AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist();
        playlist.setId(id);
        playlist.setPlaylistType(AutomaticallyGeneratedPlaylist.PlaylistType.EXPLICIT_PREFERENCES_SONGS); // Define o tipo de playlist
        playlist.setName("Explicit Songs Playlist");
        playlist.setUser(user);
        playlist.setPrivacy(Playlist.PlaylistPrivacy.PRIVATE);
        playlist.setSongs(songs);

        return playlist;
    }


    @Override
    public String toString() {
        return "AutomaticallyGeneratedPlaylist{" +
                "playlistType=" + playlistType +
                ", id=" + getId() +
                ", name='" + getName() + '\'' +
                ", user=" + getUser() +
                ", privacy=" + getPrivacy() +
                ", songs=" + getSongs() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof AutomaticallyGeneratedPlaylist)) return false;
        AutomaticallyGeneratedPlaylist that = (AutomaticallyGeneratedPlaylist) obj;
        return getId() == that.getId() &&
                getName().equals(that.getName()) &&
                getUser().equals(that.getUser()) &&
                getPrivacy() == that.getPrivacy() &&
                getSongs().equals(that.getSongs()) &&
                playlistType == that.playlistType;
    }

    @Override
    public AutomaticallyGeneratedPlaylist clone() {
        return new AutomaticallyGeneratedPlaylist(this);
    }
}
