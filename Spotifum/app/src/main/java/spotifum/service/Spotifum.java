package spotifum.service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;


import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Playlist;
import spotifum.model.Song;
import spotifum.model.User;
import spotifum.model.UserMadePlaylist;

public class Spotifum implements Serializable {
    private static final long serialVersionUID = 1L;
    private HashMap<String, User> users = new HashMap<>();
    private HashMap<Integer, Song> songs = new HashMap<>();
    private HashMap<Integer, Album> albums = new HashMap<>();
    private HashMap<Integer, Playlist> playlists = new HashMap<>();
    private HashMap<Integer, Artist> artists = new HashMap<>();

    
    // Funções para adicionar um usuário, música, álbum, playlist ou artista
    public void addUser(User user) {
        users.put(user.getUsername(), user.clone());
    }

    public void addSong(Song song) {
        songs.put(song.getId(), song.clone());
    }

    public void addAlbum(Album album) {
        albums.put(album.getId(), album.clone());
    }

    public void addPlaylist(Playlist playlist) {
        playlists.put(playlist.getId(), playlist.clone());
    }

    public void addArtist(Artist artist) {
        artists.put(artist.getId(), artist.clone());
    }


    // Getters para um usuário, música, álbum, playlist ou artista
    public User getUser(String username) {
        return users.get(username);
    }

    public Song getSong(int id) {
        return songs.get(id);
    }

    public Album getAlbum(int id) {
        return albums.get(id);
    }

    public Playlist getPlaylist(int id) {
        return playlists.get(id);
    }

    public Artist getArtist(int id) {
        return artists.get(id);
    }

    // Funções para remover um usuário, música, álbum, playlist ou artista
    public void removeUser(String username) {
        users.remove(username);
    }

    

    public void removeSong(int id) {
        // Remove a música do sistema
        Song removedSong = songs.remove(id);

        if (removedSong == null) {
            System.out.println("Erro: Música com ID " + id + " não encontrada no sistema.");
            return;
        }

        // Remove a música de todas as playlists públicas no sistema
        playlists.values().forEach(playlist -> {
            if (playlist instanceof UserMadePlaylist) {
                ((UserMadePlaylist) playlist).removeSong(id);
            }
        });

        // Remove a música de todas as playlists privadas nas bibliotecas dos utilizadores
        users.values().forEach(user -> {
            user.getLibrary().getUserPlaylists().forEach(playlist -> {
                playlist.removeSong(id);
            });
        });

        System.out.println("Música com ID " + id + " removida do sistema e de todas as playlists.");
    }

    public void removeAlbum(int id) {
        albums.remove(id);
    }

    public void removePlaylist(int id) {
        playlists.remove(id);
    }

    public void removeArtist(int id) {
        artists.remove(id);
    }


    // Getters para acessar os HashMaps
    public HashMap<String, User> getUsers() {
        return users;
    }

    public HashMap<Integer, Song> getSongs() {
        return songs;
    }

    public HashMap<Integer, Album> getAlbums() {
        return albums;
    }

    public HashMap<Integer, Playlist> getPlaylists() {
        return playlists;
    }

    public HashMap<Integer, Artist> getArtists() {
        return artists;
    }

    public Artist getOrCreateArtist(String artistName) {
        // Verifica se o artista já existe
        Artist existingArtist = artists.values().stream()
                .filter(artist -> artist.getName().equalsIgnoreCase(artistName))
                .findFirst()
                .orElse(null);

        if (existingArtist != null) {
            return existingArtist; // Retorna o artista existente
        }

        // Caso o artista não exista, cria um novo
        int nextArtistID = artists.size() + 1; // Gera o próximo ID disponível
        Artist newArtist = new Artist(nextArtistID, artistName, 0); // Supondo que 0 seja a popularidade inicial
        addArtist(newArtist); // Adiciona o novo artista ao HashMap
        System.out.println("Artista '" + artistName + "' adicionado à lista de artistas.\n");
        return newArtist; // Retorna o novo artista
    }

    // Método para salvar os dados em um arquivo
    public void save(String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(this); 
            System.out.println("Dados salvos com sucesso em " + filePath);
        } catch (IOException e) {
            System.err.println("Erro ao salvar os dados: " + e.getMessage());
        }
    }

    // Método para carregar os dados de um arquivo
    public static Spotifum load(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (Spotifum) ois.readObject(); 
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar os dados: " + e.getMessage());
            return new Spotifum();
        }
    }
}
