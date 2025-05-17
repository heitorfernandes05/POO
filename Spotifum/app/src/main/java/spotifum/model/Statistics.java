package spotifum.model;

import java.util.*;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import spotifum.model.Playlist.PlaylistPrivacy;
import spotifum.service.Spotifum;

public class Statistics {

    // 1. Qual é a música mais reproduzida
    public static Song query1(List<Song> songs) {
    return songs.stream()
                .max(Comparator.comparingInt(Song::getPlayCount))
                .orElse(null);
}

    // 2. Qual é o intérprete mais escutado
    public static Artist query2(List<Song> songs) {
        Map<Artist, Integer> artistPlayCounts = new HashMap<>();
        for (Song song : songs) {
            Artist artist = song.getArtist();
            artistPlayCounts.put(artist, artistPlayCounts.getOrDefault(artist, 0) + song.getPlayCount());
        }
        return artistPlayCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // 3. Qual é o utilizador que mais músicas ouviu num determinado período ou desde sempre
    public static User query3(List<User> users, LocalDateTime startDate, LocalDateTime endDate) {
        return users.stream()
                .max(Comparator.comparingInt(user -> user.getPlayCountInPeriod(startDate, endDate)))
                .orElse(null);
    }

    // 4. Qual é o utilizador com mais pontos
    public static User query4(List<User> users) {
        return users.stream()
                .max(Comparator.comparingInt(User::getPoints))
                .orElse(null);
    }

    // 5. Qual o tipo de música mais reproduzida
    public static String query5(List<Song> songs) {
        return songs.stream()
                .collect(Collectors.groupingBy(song -> song.getGenre().toString(), Collectors.summingInt(Song::getPlayCount)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // 6. Quantas playlists públicas existem
    public static long query6(List<Playlist> playlists) {
    return playlists.stream()
        .filter(playlist -> playlist.getPrivacy() == Playlist.PlaylistPrivacy.PUBLIC)
        .count();
    }

    // 7. Qual o utilizador com mais playlists
    public static User query7(Spotifum spotifum) {
    Optional<User> userOpt = spotifum.getUsers().values().stream()
        .max(Comparator.comparingInt(user ->
            (int) spotifum.getPlaylists().values().stream()
                .filter(playlist -> playlist.getUser().equals(user))
                .count()
        ));

    // Verifica se existe pelo menos uma playlist
    boolean hasAnyPlaylist = spotifum.getPlaylists().values().stream().findAny().isPresent();

    if (!hasAnyPlaylist || userOpt.isEmpty()) {
        System.out.println("Sem playlists");
        return null;
    }

    return userOpt.get();
}
}