package spotifum.model;

import java.util.List;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private String password;
    private String name;
    private String email;
    private String address;
    private int points;
    private SubscriptionPlan plan;
    private List<Stream> streams;
    private Library library;

    public User() {
        this.username = "";
        this.password = "";
        this.name = "";
        this.email = "";
        this.address = "";
        this.points = 0; 
        this.plan = null;
        this.streams = new ArrayList<>();
        this.library = new Library();
    }
    

    public User(String username, String password, String name, String email, String address, int points, SubscriptionPlan plan) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.address = address;
        this.points = points;
        this.plan = plan;
        this.streams = new ArrayList<>();
        this.library = new Library();
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getPoints() {
        return points;
    }

    public void addPoints(int points) {
        this.points += points;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public void setPlan(SubscriptionPlan plan) {
        this.plan = plan;
    }

    public List<Stream> getStreams() {
        return streams;
    }

    public void setStreams(List<Stream> streams) {
        this.streams = streams;
    }

    public Library getLibrary() {
        return library;
    }

    public void setLibrary(Library library) {
        this.library = library;
    }

    public void addStream(Stream stream) {
        this.streams.add(stream);
    }

    public Stream generateStream(Song song) {
        int maxId = 0;
        for (Stream stream : streams) {
            if (stream.getId() > maxId) {
                maxId = stream.getId();
            }
        }
        return new Stream(maxId + 1, song, LocalDateTime.now());
    }

    public void playContent(String content) {
        if (plan.allowsSkippingBackward()) {
            System.out.println("Playing: " + content);
        } else {
            System.out.println("Playback not allowed for your plan.");
        }
    }


    public StringBuilder getProfileDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Gerir Perfil ===\n");
        sb.append("1 - Nome: ").append(name).append("\n");
        sb.append("2 - Email: ").append(email).append("\n");
        sb.append("3 - Endereço: ").append(address).append("\n");
        sb.append("4 - Username: ").append(username).append("\n");
        sb.append("5 - Palavra-passe: ").append(password).append("\n");
        sb.append("6 - Plano: ").append(plan.getPlan()).append("\n\n");
        sb.append("Pontos: ").append(points).append("\n\n");
        sb.append("Escolha uma das opções acima para alterar (1-6), ou 0 para finalizar.\n");
        return sb;
    }


    public void calculatePoints(int songsPlayed) {
        switch (plan.getPlan()) {
            case FREE:
                addPoints(songsPlayed * 5); 
                break;
            case PREMIUM_BASE:
                addPoints(songsPlayed * 10);
                break;
            case PREMIUM_TOP:
                if (points == 0) {
                    addPoints(100);
                }
                addPoints((int) (songsPlayed * (points * 0.025)));
                break;
            default:
                System.out.println("Plano desconhecido. Não foi possível calcular os pontos.");
        }
    }

    public int getPlayCountInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
    return (int) streams.stream()
        .filter(stream -> 
            (startDate == null || !stream.getTimestamp().isBefore(startDate)) &&
            (endDate == null || !stream.getTimestamp().isAfter(endDate))
        )
        .count();
    }

    public int averageMusicStreams() {
        if (streams.isEmpty()) {
            return 0;
        }
        HashMap<Song, Integer> songStreams = new HashMap<>();
        for (Stream stream : streams) {
            Song song = stream.getSong();
            songStreams.put(song, songStreams.getOrDefault(song, 0) + 1);
        }
        int totalStreams = 0;
        for (int streamCount : songStreams.values()) {
            totalStreams += streamCount;
        }
        return totalStreams / songStreams.size();
    }

    public List<Song> getFavoriteSongs(int averageMusicStreams) {
        HashMap<Song,Integer> songsStreams = new HashMap<>();
        for (Stream stream : streams) {
            Song song = stream.getSong();
            songsStreams.put(song, songsStreams.getOrDefault(song, 0) + 1);
        }
        List<Song> favoriteSongs = new ArrayList<>();
        songsStreams.entrySet()
            .stream()
            .filter(entry -> entry.getValue() > averageMusicStreams)
            .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
            .forEach(entry -> favoriteSongs.add(entry.getKey()));
        return favoriteSongs;
    }

    public List<Artist> getFavoriteArtists() {
        HashMap<Artist,Integer> artistsStreams = new HashMap<>();
        for (Stream stream : streams) {
            Song song = stream.getSong();
            Artist artist = song.getArtist();
            artistsStreams.put(artist, artistsStreams.getOrDefault(artist, 0) + 1);
        }
        List<Artist> favoriteArtists = new ArrayList<>();
        artistsStreams.entrySet()
            .stream()
            .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
            .forEach(entry -> favoriteArtists.add(entry.getKey()));
        return favoriteArtists;
        
    }

    public List<Song.Genre> getFavoriteGenres() {
        HashMap<Song.Genre,Integer> genresStreams = new HashMap<>();
        for (Stream stream : streams) {
            Song song = stream.getSong();
            Song.Genre genre = song.getGenre();
            genresStreams.put(genre, genresStreams.getOrDefault(genre, 0) + 1);
        }
        List<Song.Genre> favoriteGenres = new ArrayList<>();
        genresStreams.entrySet()
            .stream()
            .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
            .forEach(entry -> favoriteGenres.add(entry.getKey()));
        return favoriteGenres;
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                ", points=" + points +
                ", plan=" + plan +
                ", streams=" + streams +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return points == user.points && username.equals(user.username) && name.equals(user.name) && email.equals(user.email) && address.equals(user.address) && plan.equals(user.plan);
    }

    @Override
    public User clone() {
        User clonedUser = new User(this.username, this.password, this.name, this.email, this.address, this.points, this.plan);
        clonedUser.streams = new ArrayList<>(this.streams); // Clona a lista de streams
        clonedUser.library = this.library; // Compartilha a mesma instância de Library
        return clonedUser;
    }
}