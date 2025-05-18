package spotifum.service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.Optional;

import spotifum.main.App;
import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.AutomaticallyGeneratedPlaylist;
import spotifum.model.FreePlan;
import spotifum.model.Playlist;
import spotifum.model.PremiumBasePlan;
import spotifum.model.PremiumTopPlan;
import spotifum.model.Song;
import spotifum.model.SubscriptionPlan;
import spotifum.model.User;
import spotifum.model.UserMadePlaylist;
import spotifum.model.ExplicitSong;
import spotifum.model.MultimediaSong;

public class Spotifum implements Serializable {
    private static final long serialVersionUID = 1L;
    private HashMap<String, User> users = new HashMap<>();
    private HashMap<Integer, Song> songs = new HashMap<>();
    private HashMap<Integer, Album> albums = new HashMap<>();
    private HashMap<Integer, Playlist> playlists = new HashMap<>();
    private HashMap<Integer, Artist> artists = new HashMap<>();

    
    // Funções para adicionar um usuário, música, álbum, playlist ou artista
    public void addUser(User user) {
        users.put(user.getUsername(), user);
    }

    public void addSong(Song song) {
        songs.put(song.getId(), song);
    }

    public void addAlbum(Album album) {
        albums.put(album.getId(), album);
    }

    public void addPlaylist(Playlist playlist) {
        playlists.put(playlist.getId(), playlist);
    }

    public void addArtist(Artist artist) {
        artists.put(artist.getId(), artist);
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
            throw new IllegalArgumentException("\nErro: Música com ID " + id + " não encontrada no sistema.");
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
        HashMap<String, User> clonedUsers = new HashMap<>();
        for (User user : users.values()) {
            clonedUsers.put(user.getUsername(), user.clone());
        }
        return clonedUsers;
    }

    public HashMap<Integer, Song> getSongs() {
        HashMap<Integer, Song> clonedSongs = new HashMap<>();
        for (Song song : songs.values()) {
            clonedSongs.put(song.getId(), song.clone());
        }
        return clonedSongs;
    }

    public boolean isSongInPlaylist(int songID, int playlistID) {
        Playlist playlist = getPlaylist(playlistID);
        if (playlist != null) {
            return playlist.getSongs().containsKey(songID);
        }
        return false;
    }

    public HashMap<Integer, Album> getAlbums() {
        HashMap<Integer, Album> clonedAlbums = new HashMap<>();
        for (Album album : albums.values()) {
            clonedAlbums.put(album.getId(), album.clone());
        }
        return clonedAlbums;
    }

    public HashMap<Integer, Playlist> getPlaylists() {
        HashMap<Integer, Playlist> clonedPlaylists = new HashMap<>();
        for (Playlist playlist : playlists.values()) {
            clonedPlaylists.put(playlist.getId(), playlist.clone());
        }
        return clonedPlaylists;
    }

    public HashMap<Integer, Artist> getArtists() {
        HashMap<Integer, Artist> clonedArtists = new HashMap<>();
        for (Artist artist : artists.values()) {
            clonedArtists.put(artist.getId(), artist.clone());
        }
        return clonedArtists;
    }


    // Função para buscar álbuns dos users
    public List<Album> getAlbumsForUser(User user) {
        if (user.getUsername().equals("admin")) {
            // Retorna todos os álbuns do sistema
            return new ArrayList<>(albums.values());
        } else {
            // Retorna os álbuns da biblioteca do usuário
            List<Album> albums = new ArrayList<>();
            for (Album album : user.getLibrary().getAlbums()) {
                albums.add(album.clone());
            }
            return albums;
        }
    }


    // Função para buscar playlists dos users

    public List<Playlist> getPlaylistsForUser(User user) {
        if (user.getUsername().equals("admin")) {
            // Retorna todas as playlists do sistema diretamente
            return new ArrayList<>(playlists.values());
        } else {
            // Retorna as playlists da biblioteca do usuário diretamente
            return new ArrayList<>(user.getLibrary().getUserPlaylists());
        }
    }

    public List<UserMadePlaylist> getUserMadePlaylistsForUser(User user) {
        List<UserMadePlaylist> userPlaylists = new ArrayList<>();
        for (Playlist playlist : playlists.values()) {
            if (playlist instanceof UserMadePlaylist && playlist.getUser().getUsername().equals(user.getUsername())) {
            userPlaylists.add((UserMadePlaylist) playlist.clone());
            }
        }
        return userPlaylists;
    }

    public UserMadePlaylist getUserMadePlaylistById(int playlistID, User user) {
        for (Playlist playlist : playlists.values()) {
            if (playlist instanceof UserMadePlaylist && playlist.getId() == playlistID && playlist.getUser().getUsername().equals(user.getUsername())) {
                return (UserMadePlaylist) playlist.clone();
            }
        }
        return null;
    }

    public List<AutomaticallyGeneratedPlaylist> getAutoPlaylistsForUser(User user) {
        List<AutomaticallyGeneratedPlaylist> autoPlaylists = new ArrayList<>();
        for (Playlist playlist : playlists.values()) {
            if (playlist instanceof AutomaticallyGeneratedPlaylist && playlist.getUser().getUsername().equals(user.getUsername())) {
                autoPlaylists.add((AutomaticallyGeneratedPlaylist) playlist.clone());
            }
        }
        return autoPlaylists;
    }

    public AutomaticallyGeneratedPlaylist getAutoPlaylistById(int playlistID, User user) {
        for (Playlist playlist : playlists.values()) {
            if (playlist instanceof AutomaticallyGeneratedPlaylist && playlist.getId() == playlistID && playlist.getUser().getUsername().equals(user.getUsername())) {
                return (AutomaticallyGeneratedPlaylist) playlist.clone();
            }
        }
        return null;
    }


    // Função para buscar todas as playlists públicas
    public HashMap<Integer, Playlist> getPublicPlaylists() {
        HashMap<Integer, Playlist> publicPlaylists = new HashMap<>();
        for (Playlist playlist : playlists.values()) {
            if (playlist.getPrivacy() == Playlist.PlaylistPrivacy.PUBLIC) {
                publicPlaylists.put(playlist.getId(), playlist.clone());
            }
        }
        return publicPlaylists;
    }


    // Função para buscar as músicas de uma playlist
    public List<Song> getSongsFromPlaylist(int playlistID, String username) throws IllegalArgumentException {
        Playlist playlist = getPlaylist(playlistID);

        if (playlist == null) {
            throw new IllegalArgumentException("Erro: Não existe uma playlist com o ID " + playlistID + ".");
        }

        if (playlist.getPrivacy() != Playlist.PlaylistPrivacy.PUBLIC && !playlist.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("Erro: Apenas playlists públicas podem ser acessadas.");
        }

        // Retorna uma lista clonada das músicas
        List<Song> clonedSongs = new ArrayList<>();
        for (Song song : playlist.getSongs().values()) {
            clonedSongs.add(song.clone());
        }
        return clonedSongs;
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
        int nextArtistID = getNextAvailableId(artists); // Gera o próximo ID disponível
        Artist newArtist = new Artist(nextArtistID, artistName, 0); // Supondo que 0 seja a popularidade inicial
        addArtist(newArtist); // Adiciona o novo artista ao HashMap
        
        return newArtist; // Retorna o novo artista
    }


    // Método para salvar os dados em um arquivo
    public void save(String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(this); 
        } catch (IOException e) {
            System.err.println("\nErro ao salvar os dados: " + e.getMessage());
        }
    }

    // Método para carregar os dados de um arquivo
    public static Spotifum load(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (Spotifum) ois.readObject(); 
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("\nErro ao carregar os dados: " + e.getMessage());
            return new Spotifum();
        }
    }


    // FUNÇÃO PARA VALIDAR OS INPUTS
    public static void validateInputNotEmpty(String input) throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("\nErro: Entrada vazia. Por favor, insira um valor válido.\n");
        }
    }



    // FUNÇÃO PARA REALIZAR O LOGIN

    public void loginUser(String username, String password) {
        try {
            if (username.equals("admin") && password.equals("admin")) {
                App.menuAdmin();
                return;
            }
            // Verifica se o username existe
            User user = this.getUser(username);
            if (user == null) {
                throw new IllegalArgumentException("Erro: Nome de utilizador não encontrado.\n");
            }

            // Verifica se a palavra-passe está correta
            if (!user.getPassword().equals(password)) {
                throw new IllegalArgumentException("Erro: Palavra-passe inválida.\n");
            }

            // Verifica o tipo de subscrição do utilizador e redireciona para o menu correspondente
            SubscriptionPlan plan = user.getPlan();
            if (plan instanceof FreePlan) {
                App.menuFreeUser(user.clone());
            } else if (plan instanceof PremiumBasePlan) {
                App.menuPremiumUser(user.clone());
            } else if (plan instanceof PremiumTopPlan) {
                App.menuPremiumUser(user.clone());
            } else {
                throw new IllegalArgumentException("Erro: Tipo de subscrição desconhecido.\n");
            }
        } catch (IllegalArgumentException e) {
            // Exibe a mensagem de erro no terminal
            throw new IllegalArgumentException(e.getMessage());
        }
    }


    // FUNCÃO PARA REALIZAR O REGISTO

    public void registerUser(String username, String password, String email, String address, String planString) {
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("\nErro: O nome de utilizador '" + username + "' já existe.");
        }
    
        SubscriptionPlan plan;
        switch (planString.toUpperCase()) {
            case "PREMIUM_BASE":
                plan = new PremiumBasePlan();
                break;
            case "PREMIUM_TOP":
                plan = new PremiumTopPlan();
                break;
            case "FREE":
                plan = new FreePlan();
                break;
            default:
                throw new IllegalArgumentException("\nPlano inválido ou não especificado. Usando plano padrão: FREE.");
        }

        int points = (plan instanceof PremiumTopPlan) ? 100 : 0;
    
        User newUser = new User(username, password, username, email, address, points, plan);
        addUser(newUser.clone()); // Adiciona o usuário ao sistema
    }

    public boolean updateUserAccount(User user, int option, String newValue, String oldUsername) throws IllegalArgumentException {
        switch  (option) {
            case 1:
                user.setName(newValue);
                break;
            case 2:
                user.setEmail(newValue);
                break;
            case 3:
                user.setAddress(newValue);
                break;
            case 4:
                user.setUsername(newValue);
                updateUser(user, oldUsername);
                break;
            case 5:
                user.setPassword(newValue);
                break;
            case 6:
                int planOption = Integer.parseInt(newValue);
                if (planOption == 1) {
                    user.setPlan(new FreePlan());
                } else if (planOption == 2) {
                    user.setPlan(new PremiumBasePlan());
                } else if (planOption == 3) {
                    user.setPlan(new PremiumTopPlan());
                } else {
                    throw new IllegalArgumentException("\nOpção inválida. Por favor, escolha 1, 2 ou 3.");
                }
                break;
            default:
                throw new IllegalArgumentException("\nOpção inválida. Por favor, escolha uma opção válida.");
        }
        return true; 
    }


    // FUNÇÃO PARA TOCAR MÚSICA ALEATÓRIA

    public Song chooseRandomSong() {
        if (albums.isEmpty())
            throw new IllegalStateException("\nNo albums in the system.");

        // 1) Pick a random album
        List<Album> albumList = new ArrayList<>(albums.values());
        Random rnd = new Random();
        Album randomAlbum = albumList.get(rnd.nextInt(albumList.size()));

        // 2) Get the song-ID keys in insertion order
        LinkedHashMap<Integer, Song> songsMap = randomAlbum.getSongs();
        List<Integer> songIdList = new ArrayList<>(songsMap.keySet());
        if (songIdList.isEmpty())
            throw new IllegalStateException("\nNo songs in album " + randomAlbum.getTitle());

        // 3) Pick a random position in that ID list
        int songIndex = rnd.nextInt(songIdList.size());

        // 4) Fetch the actual song ID, then lookup the Song by ID
        int randomSongId = songIdList.get(songIndex);
        Song randomSong     = songsMap.get(randomSongId);

        return randomSong.clone();
    }


    public void addAlbumToLibrary(User user, int albumID) throws IllegalArgumentException {
        Album album = getAlbum(albumID); // Obtém o álbum pelo ID
        if (album == null) {
            throw new IllegalArgumentException("\nErro: Não existe um álbum com o ID " + albumID + ".");
        }
    
        // Verifica se o álbum já está na biblioteca do usuário
        if (user.getLibrary().getAlbums().contains(album)) {
            throw new IllegalArgumentException("\nErro: O álbum '" + album.getTitle() + "' já está na sua biblioteca.");
        }

        // Adiciona o álbum à biblioteca do usuário
        user.getLibrary().addAlbum(album);
    }

    public void removeAlbumFromSystem(int albumID) throws IllegalArgumentException {
        Album album = getAlbum(albumID); // Obtém o álbum pelo ID
        if (album == null) {
            throw new IllegalArgumentException("Erro: Não existe um álbum com o ID " + albumID + ".\n");
        }

        // Remove todas as músicas associadas ao álbum
        album.getSongs().values().forEach(song -> removeSong(song.getId()));

        // Remove o álbum do sistema
        removeAlbum(albumID);
    }


    // FUNÇÃO PARA REMOVER ALBUM DA BIBLIOTECA
    public void removeAlbumFromLibrary(User user, int albumID) throws IllegalArgumentException {
        Album album = user.getLibrary().getAlbums().stream()
                .filter(a -> a.getId() == albumID)
                .findFirst()
                .orElse(null);
    
        if (album == null) {
            throw new IllegalArgumentException("\nErro: Não existe um álbum com o ID " + albumID + " na sua biblioteca.");
        }
    
        // Remove o álbum da biblioteca do usuário
        user.getLibrary().removeAlbum(album);
    }


    // FUNÇÃO PARA CRIAR PLAYLISTS
    public void createPlaylist(User user, String playlistName, Playlist.PlaylistPrivacy privacy) {
        int playlistID = getNextAvailableId(playlists); // Gera o próximo ID disponível
        UserMadePlaylist newPlaylist = new UserMadePlaylist(playlistID, playlistName, user, privacy, new LinkedHashMap<>());

        // Adiciona a playlist à biblioteca do usuário
        user.getLibrary().addUserPlaylist(newPlaylist);

        // Adiciona a playlist ao sistema
        addPlaylist(newPlaylist);
    }


    // ADICIONAR PLAYLIST A BIBLIOTECA
    public void addPlaylistToLibrary(User user, int playlistID) throws IllegalArgumentException {
        Playlist playlist = getPlaylist(playlistID); // Obtém a playlist pelo ID
        if (playlist == null) {
            throw new IllegalArgumentException("Erro: Não existe uma playlist com o ID " + playlistID + ".\n");
        }
    
        // Verifica se a playlist é do tipo UserMadePlaylist
        if (!(playlist instanceof UserMadePlaylist)) {
            throw new IllegalArgumentException("Erro: Apenas playlists do tipo 'UserMadePlaylist' podem ser adicionadas à biblioteca.\n");
        }
    
        UserMadePlaylist userMadePlaylist = (UserMadePlaylist) playlist;
    
        // Verifica se a playlist é pública
        if (userMadePlaylist.getPrivacy() != Playlist.PlaylistPrivacy.PUBLIC) {
            throw new IllegalArgumentException("Erro: Apenas playlists públicas podem ser adicionadas à biblioteca.\n");
        }
    
        // Adiciona a playlist à biblioteca do usuário
        user.getLibrary().addUserPlaylist(userMadePlaylist);
    }


    // FUNÇÃO PARA REMOVER PLAYLIST DO SISTEMA

    public void removePlaylistFromSystem(int playlistID) throws IllegalArgumentException {
        Playlist playlist = getPlaylist(playlistID); // Obtém a playlist pelo ID
        if (playlist == null) {
            throw new IllegalArgumentException("\nErro: Não existe uma playlist com o ID " + playlistID + ".");
        }
    
        // Remove a playlist do sistema
        removePlaylist(playlistID);
    
        // Remove a playlist das bibliotecas dos usuários
        users.values().forEach(user -> 
            user.getLibrary().getUserPlaylists().removeIf(p -> p.getId() == playlistID)
        );
    }

    
    // FUNÇÃO PARA ADICIONAR MUSICA A PLAYLIST

    public void addSongToPlaylist(User user, int playlistID, int songID) throws IllegalArgumentException {
        Playlist genericPlaylist = playlists.get(playlistID);

        // Verifica se a playlist existe e é do tipo UserMadePlaylist
        if (!(genericPlaylist instanceof UserMadePlaylist)) {
            throw new IllegalArgumentException("\nErro: Apenas playlists criadas manualmente pelo utilizador podem ser selecionadas.");
        }

        UserMadePlaylist playlist = (UserMadePlaylist) genericPlaylist;

        // Verifica se a playlist pertence ao usuário atual
        if (!playlist.getUser().getUsername().equals(user.getUsername())) {
            throw new IllegalArgumentException("\nErro: A playlist selecionada não pertence ao utilizador atual.");
        }

        // Verifica se a música existe
        Song song = getSong(songID);
        if (song == null) {
            throw new IllegalArgumentException("\nErro: Não existe uma música com o ID " + songID + ".");
        }

        // Adiciona a música à playlist
        playlist.addSong(song);

        // Atualiza os atributos da playlist
        playlist.setSongCount(playlist.getSongs().size());
        playlist.setTotalDuration(playlist.getSongs().values().stream()
            .mapToInt(Song::getDurationSeconds)
            .sum());
    }


    // FUNÇÃO QUE REMOVE MUSICAS DA PLAYLIST
    public void removeSongFromPlaylist(User user, int playlistID, int songID) throws IllegalArgumentException {
        Playlist genericPlaylist = playlists.get(playlistID);
    
        // Verifica se a playlist existe e é do tipo UserMadePlaylist
        if (!(genericPlaylist instanceof UserMadePlaylist)) {
            throw new IllegalArgumentException("\nErro: Apenas playlists criadas manualmente pelo utilizador podem ser selecionadas.");
        }
    
        UserMadePlaylist playlist = (UserMadePlaylist) genericPlaylist;
    
        // Verifica se a playlist pertence ao usuário atual
        if (!playlist.getUser().getUsername().equals(user.getUsername())) {
            throw new IllegalArgumentException("\nErro: A playlist selecionada não pertence ao utilizador atual.");
        }
    
        // Verifica se a música existe na playlist
        Song song = playlist.getSong(songID);
        if (song == null) {
            throw new IllegalArgumentException("\nErro: Não existe uma música com o ID " + songID + " na playlist selecionada.");
        }
    
        // Remove a música da playlist
        playlist.removeSong(songID);
        playlist.setSongCount(playlist.getSongs().size());
        playlist.setTotalDuration(playlist.getSongs().values().stream()
            .mapToInt(Song::getDurationSeconds)
            .sum());

    }


    // FUNÇÃO PARA REMOVER UTILIZADOR
    public void removeUserByUsername(String username) throws IllegalArgumentException {
        validateInputNotEmpty(username); // Valida se o input não está vazio
    
        if (!users.containsKey(username)) {
            throw new IllegalArgumentException("\nErro: Utilizador '" + username + "' não encontrado.");
        }
    
        // Remove o usuário do sistema
        users.remove(username);
    }
    

    // FUNÇÃO PARA ADICIONAR MUSICA A ALBUM
    public void addSongToAlbum(int albumID, String songName, String artistName, String publisher, String lyrics, String musicNotation, String genreString, int duration, String multimediaString, int type) throws IllegalArgumentException {

        Album album = getAlbum(albumID); // Obtém o álbum pelo ID
        if (album == null) {
            throw new IllegalArgumentException("\nErro: Álbum com ID " + albumID + " não encontrado.");
        }
    
        // Obtém ou cria o artista
        Artist artist = getOrCreateArtist(artistName);
    
        // Converte o gênero para o enum
        Song.Genre genre;
        try {
            genre = Song.stringToGenre(genreString);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("\nErro: Gênero inválido. Por favor, insira um gênero válido.");
        }

        LinkedHashMap<Integer, Song> songsAlbum = album.getSongs();
    
        // Cria a nova música
        int songID = getNextAvailableSongId(songsAlbum, albumID); // Gera o próximo ID disponível

        switch (type) {
            case 1:
                ExplicitSong song1 = new ExplicitSong(songID, album.getTitle(), songName, artist, publisher, lyrics, musicNotation, genre, duration, 0);
                album.addSong(song1);
                addSong(song1);
                break;
            case 2:
                MultimediaSong song2 = new MultimediaSong(songID, album.getTitle(), songName, artist, publisher, lyrics, musicNotation, genre, duration, 0, multimediaString);
                album.addSong(song2);
                addSong(song2);
                break;
            case 3:

                Song song = new Song(songID, album.getTitle(), songName, artist, publisher, lyrics, musicNotation, genre, duration, 0);
                album.addSong(song);
                addSong(song);
                break;
            default:
                throw new IllegalArgumentException("\nErro: Tipo de música inválido. Por favor, insira 1 (Explícita), 2 (Multimídia) ou 3 (Normal).");
        }
    }


    // FUNÇÃO PARA CRIAR ALBUM
    public void createAlbum(String title, String artistName, String publisher, int year) throws IllegalArgumentException {
        if (year <= 0) {
            throw new IllegalArgumentException("\nErro: Ano de lançamento inválido. Por favor, insira um ano válido.");
        }
    
        // Obtém ou cria o artista
        Artist artist = getOrCreateArtist(artistName);
    
        // Gera o próximo ID disponível para o álbum
        int albumID = getNextAvailableId(albums);
    
        // Cria o novo álbum
        Album newAlbum = new Album(albumID, title, artist, publisher, year);
    
        // Adiciona o álbum ao sistema
        addAlbum(newAlbum);
    }

    
    // FUNÇÃO PARA DETERMINAR A PRIVACIDADE DA PLAYLIST
    public Playlist.PlaylistPrivacy determinePlaylistPrivacy(int privacyOption) {
        if (privacyOption == 1) {
            return Playlist.PlaylistPrivacy.PUBLIC;
        } else if (privacyOption == 2) {
            return Playlist.PlaylistPrivacy.PRIVATE;
        } else {
            throw new IllegalArgumentException("\nErro: Opção inválida. Por favor, escolha 1 (Pública) ou 2 (Privada).");
        }
    }


    // FUNÇÃO PARA ENCONTRAR O PROXIMO ID DISPONÍVEL
    private int getNextAvailableId(HashMap<Integer, ?> map) {
        int id = 1; 
        while (map.containsKey(id)) {
            id++; 
        }
        return id;
    }

    private int getNextAvailableSongId(LinkedHashMap<Integer, Song> map, int albumID) {
        int id = albumID * 100 + 1;
        while (map.containsKey(id)) {
            id++;
        }
        return id;
    }


    // Função para atualizar um usuário
    public void updateUser(User user, String oldUsername) {
            users.remove(oldUsername);
    
            // Adiciona o usuário com o novo username
            users.put(user.getUsername(), user.clone());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Spotifum)) return false;
        Spotifum spotifum = (Spotifum) o;
        return users.equals(spotifum.users) &&
                songs.equals(spotifum.songs) &&
                albums.equals(spotifum.albums) &&
                playlists.equals(spotifum.playlists) &&
                artists.equals(spotifum.artists);
    }

    //QUERIES


    // 1. Qual é a música mais reproduzida
    public Song query1() {
        return (songs.values().stream()
                .max(Comparator.comparingInt(Song::getPlayCount))
                .orElse(null)).clone();
    }

    // 2. Qual é o intérprete mais escutado
    public Artist query2() {
        int maxStreamCount = 0;
        Artist mostListenedArtist = new Artist();
        for (Artist artist : artists.values()) {
            if (artist.getStreamCount() > maxStreamCount) {
                maxStreamCount = artist.getStreamCount();
                mostListenedArtist = artist;
            }
        }
        return mostListenedArtist.clone();
    }

    // 3. Qual é o utilizador que mais músicas ouviu num determinado período ou desde sempre
    public User query3(LocalDateTime startDate, LocalDateTime endDate) {
        return (users.values().stream()
                .max(Comparator.comparingInt(user -> user.getPlayCountInPeriod(startDate, endDate)))
                .orElse(null)).clone();
    }

    // 4. Qual é o utilizador com mais pontos
    public User query4() {
        return (users.values().stream()
                .max(Comparator.comparingInt(User::getPoints))
                .orElse(null)).clone();
    }

    // 5. Qual o tipo de música mais reproduzida
    public String query5() {
        return songs.values().stream()
                .collect(Collectors.groupingBy(song -> song.getGenre().toString(), Collectors.summingInt(Song::getPlayCount)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // 6. Quantas playlists públicas existem
    public long query6() {
        return playlists.values().stream()
                .filter(playlist -> playlist.getPrivacy() == Playlist.PlaylistPrivacy.PUBLIC)
                .count();
    }

    // 7. Qual o utilizador com mais playlists
    public User query7() {
        Optional<User> userOpt = users.values().stream()
            .max(Comparator.comparingInt(user ->
            (int) playlists.values().stream()
            .filter(playlist -> playlist.getUser().equals(user))
            .count()
            ));

        // Verifica se existe pelo menos uma playlist
        boolean hasAnyPlaylist = playlists.values().stream().findAny().isPresent();

        if (!hasAnyPlaylist || userOpt.isEmpty()) {
            System.out.println("Sem playlists");
            return null;
        }

        return userOpt.get().clone();
    }



}
