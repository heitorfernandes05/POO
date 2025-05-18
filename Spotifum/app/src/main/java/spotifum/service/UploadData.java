package spotifum.service;

import java.io.FileReader;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.ExplicitSong;
import spotifum.model.FreePlan;
import spotifum.model.MultimediaSong;
import spotifum.model.PremiumBasePlan;
import spotifum.model.PremiumTopPlan;
import spotifum.model.Song;
import spotifum.model.SubscriptionPlan;
import spotifum.model.User;

public class UploadData {

    public static void loadDataFromJson(String filePath, Spotifum spotifum) {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader(filePath)) {
            JsonObject jsonData = gson.fromJson(reader, JsonObject.class);

            // Load artists
            JsonArray artistsArray = jsonData.getAsJsonArray("artists");
            for (JsonElement artistElement : artistsArray) {
                JsonObject artistObject = artistElement.getAsJsonObject();
                int id = artistObject.get("id").getAsInt();
                String name = artistObject.get("name").getAsString();
                int streamCount = artistObject.get("streamCount").getAsInt();

                Artist artist = new Artist(id, name, streamCount);
                spotifum.addArtist(artist);
            }

            // Load albums
            JsonArray albumsArray = jsonData.getAsJsonArray("albums");
            for (JsonElement albumElement : albumsArray) {
                JsonObject albumObject = albumElement.getAsJsonObject();
                int id = albumObject.get("id").getAsInt();
                String title = albumObject.get("title").getAsString();
                int artistId = albumObject.get("artistId").getAsInt();
                String publisher = albumObject.get("publisher").getAsString();
                int year = albumObject.get("year").getAsInt();

                Artist artist = spotifum.getArtist(artistId);
                Album album = new Album(id, title, publisher, year);
                album.setArtist(artist);
                spotifum.addAlbum(album);
            }

            // Load songs
            JsonArray songsArray = jsonData.getAsJsonArray("songs");
            for (JsonElement songElement : songsArray) {
                JsonObject songObject = songElement.getAsJsonObject();
                int id = songObject.get("id").getAsInt();
                int albumId = songObject.get("albumId").getAsInt();
                String title = songObject.get("title").getAsString();
                int artistId = songObject.get("artistId").getAsInt();
                String publisher = songObject.get("publisher").getAsString();
                String lyrics = songObject.get("lyrics").getAsString();
                String musicNotation = songObject.get("musicNotation").getAsString();
                Song.Genre genre = Song.stringToGenre(songObject.get("genre").getAsString());
                int durationSeconds = songObject.get("durationSeconds").getAsInt();
                int playCount = songObject.get("playCount").getAsInt();
                String type = songObject.get("type").getAsString();

                Artist artist = spotifum.getArtist(artistId);
                Album album = spotifum.getAlbum(albumId);
                Song song;

                switch (type) {
                    case "ExplicitSong":
                        song = new ExplicitSong(id, album.getTitle(), title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount);
                        break;
                    case "MultimediaSong":
                        String multimediaContent = songObject.get("multimediaContent").getAsString();
                        song = new MultimediaSong(id, album.getTitle(), title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount, multimediaContent);
                        break;
                    default:
                        song = new Song(id, album.getTitle(), title, artist, publisher, lyrics, musicNotation, genre, durationSeconds, playCount);
                        break;
                }

                album.addSong(song);
                spotifum.addSong(song);
            }

            // Load users
            JsonArray usersArray = jsonData.getAsJsonArray("users");
            for (JsonElement userElement : usersArray) {
                JsonObject userObject = userElement.getAsJsonObject();
                String username = userObject.get("username").getAsString();
                String password = userObject.get("password").getAsString();
                String name = userObject.get("name").getAsString();
                String email = userObject.get("email").getAsString();
                String address = userObject.get("address").getAsString();
                int points = userObject.get("points").getAsInt();
                String planType = userObject.get("plan").getAsString();

                SubscriptionPlan plan;
                switch (planType) {
                    case "PREMIUM_BASE":
                        plan = new PremiumBasePlan();
                        break;
                    case "PREMIUM_TOP":
                        plan = new PremiumTopPlan();
                        break;
                    default:
                        plan = new FreePlan();
                        break;
                }

                User user = new User(username, password, name, email, address, points, plan);
                spotifum.addUser(user);
            }

        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
        }
    }
}
