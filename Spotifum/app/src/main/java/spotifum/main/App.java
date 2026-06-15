package spotifum.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.AutomaticallyGeneratedPlaylist;
import spotifum.model.Library;
import spotifum.model.Playlist;
import spotifum.model.PremiumBasePlan;
import spotifum.model.PremiumTopPlan;
import spotifum.model.Song;
import spotifum.model.User;
import spotifum.model.UserMadePlaylist;
import spotifum.service.Spotifum;


public class App {
    private static final String DATA_FILE = "spotifum_data.ser";
    private static Spotifum spotifum;

    public static void main(String[] args) {

        // Carregar os dados ao iniciar
        spotifum = Spotifum.load(DATA_FILE);

        // String jsonFilePath =
        // App.class.getClassLoader().getResource("Data.json").getPath();
        // File file = new File(jsonFilePath);
        // if (!file.exists()) {
        // System.err.println("JSON file not found at: " + jsonFilePath);
        // return;
        // }
        // UploadData.loadDataFromJson(jsonFilePath, spotifum);

        cleanConsole();
        menuInicial();
    }

    public String getGreeting() {
        return "Spotifum\n";
    }

    public static void menuInicial() {
        while (true) {
            cleanConsole();
            System.out.println("=== Menu Inicial ===");
            String[] opcoes = {
                    "👤 Login",
                    "🔒 Registar",
                    "❌ Sair"
            };

            NewMenu menu = new NewMenu(opcoes, "=== Menu Inicial ===");

            menu.setHandler(1, App::menuLogin);
            menu.setHandler(2, App::menuRegister);

            menu.setHandler(3, () -> {
                System.out.println("Saindo do programa...");
                spotifum.save(DATA_FILE);
                System.exit(0);
            });

            menu.run();
        }
    }

    // MENU DE LOGIN E REGISTO

    public static void menuLogin() {
        cleanConsole();
        System.out.println("=== Login ===");
    
        System.out.println("Nome de utilizador: ");
        String username = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.println("=== Login ===");
        System.out.println("Palavra-passe: ");
        String password = NewMenu.getScanner().nextLine();
        cleanConsole();

        // Chama a função realizarLogin
        try{
            spotifum.loginUser(username, password);
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
            pauseForKeyPress();
        }

    }

    public static void menuRegister() {
        cleanConsole();
        System.out.println("=== Registar ===");
        System.out.println("Nome de utilizador (ou 0 para finalizar): ");
        String username = NewMenu.getScanner().nextLine();
        if (username.equals("0")) {
            return;
        }
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Palavra-passe (ou 0 para finalizar): ");
        String password = NewMenu.getScanner().nextLine();
        if (password.equals("0")) {
            return;
        }
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Email (ou 0 para finalizar): ");
        String email = NewMenu.getScanner().nextLine();
        if (email.equals("0")) {
            return;
        }
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Endereço (ou 0 para finalizar): ");
        String address = NewMenu.getScanner().nextLine();
        if (address.equals("0")) {
            return;
        }
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Plano de subscrição (FREE, PREMIUM_BASE ou PREMIUM_TOP) (ou 0 para finalizar): ");
        String planString = NewMenu.getScanner().nextLine();
        if (planString.equals("0")) {
            return;
        }
        cleanConsole();


        try {
            spotifum.registerUser(username, password, email, address, planString);
            System.out.println("Utilizador '" + username + "' registado com sucesso no plano " + planString.toUpperCase() + "!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        pauseForKeyPress();
    }

    // MENUS UTILIZADORES

    // MENU DO UTILIZADOR FREE
    public static void menuFreeUser(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "🎼 Tocar Música Aleatória",
            "⚙️\tGerir Perfil",
            "🔙 Log out"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador FREE ===");

        utilizadorMenu.setHandler(1, App::displayMusics);
        utilizadorMenu.setHandler(2, () -> playRandomSong(currentUser)); // Passa o utilizador atual
        utilizadorMenu.setHandler(3, () -> updateAccount(currentUser)); // Passa o utilizador atual
        utilizadorMenu.setHandler(4, App::menuInicial);

        utilizadorMenu.run();
    }

    // MENU DO UTILIZADOR PREMIUM
    public static void menuPremiumUser(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📜 Listar Álbuns existentes",
            "📋 Listar Playlists Públicas",
            "📚 Aceder Biblioteca",
            "⚙️\tGerir Perfil",
            "🔙 Log out"
        };

        String titleMenu = String.format("=== Menu Utilizador %s ===", currentUser.getPlan().planToString());
        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, titleMenu);

        User admin = spotifum.getUser("admin");

        utilizadorMenu.setHandler(1, App::displayMusics);
        utilizadorMenu.setHandler(2, () -> displayLibraryAlbums(admin));
        utilizadorMenu.setHandler(3, () -> displayPublicsPlaylists());
        utilizadorMenu.setHandler(4, () -> library(currentUser));
        utilizadorMenu.setHandler(5, () -> updateAccount(currentUser));
        utilizadorMenu.setHandler(6, () ->{
                spotifum.save(DATA_FILE);
                App.menuInicial();
            });

        utilizadorMenu.run();
    }

    // MENU DA BIBLIOTECA BASE
    public static void library(User user) {
        cleanConsole();
        String[] opcoesUtilizador = {
                "📀 Gerir Álbuns",
                "📝 Gerir Playlists",
                "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Biblioteca ===");

        utilizadorMenu.setHandler(1, () -> AlbumsLibraryMenu(user));
        if (user.getPlan() instanceof PremiumBasePlan) {
            utilizadorMenu.setHandler(2, () -> manageBasePlaylists(user));
        } else {
            utilizadorMenu.setHandler(2, () -> manageTopPlaylists(user));
        }
        utilizadorMenu.setHandler(3, () -> menuPremiumUser(user));

        utilizadorMenu.run();
    }

    // MENU GESTÃO DE ÁLBUMS
    public static void AlbumsLibraryMenu(User user) {
        cleanConsole();
        String[] opcoesUtilizador = {
                "🎵 Tocar Álbum",
                "➕ Adicionar Álbum",
                "❌ Remover Álbum",
                "📜 Listar Álbuns da biblioteca",
                "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão dos Álbuns ===");

        utilizadorMenu.setHandler(1, () -> playAlbum(user));
        utilizadorMenu.setHandler(2, () -> addAlbumToLibrary(user));
        utilizadorMenu.setHandler(3, () -> removeAlbum(user));
        utilizadorMenu.setHandler(4, () -> displayLibraryAlbums(user));
        utilizadorMenu.setHandler(5, () -> library(user));

        utilizadorMenu.run();
    }

    // MENU DE GESTÃO DAS PLAYLISTS PREMIUM_BASE
    public static void manageBasePlaylists(User user) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Tocar Playlist",
            "📝 Criar Playlist",
            "➕ Adicionar Música à Playlist",
            "❌ Remover Música da Playlist",
            "➕ Adicionar Playlist pública à biblioteca",
            "📋 Listar Playlists da biblioteca",
            "❌ Remover Playlist",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists PREMIUM_BASE ===");

        utilizadorMenu.setHandler(1, () -> playUserMadePlaylist(user));
        utilizadorMenu.setHandler(2, () -> createPlaylist(user));
        utilizadorMenu.setHandler(3, () -> addSongPlaylist(user));
        utilizadorMenu.setHandler(4, () -> removeMusicFromPlaylist(user));
        utilizadorMenu.setHandler(5, () -> addPlaylistToLibrary(user));
        utilizadorMenu.setHandler(6, () -> displayPlaylistsLibrary(user));
        utilizadorMenu.setHandler(7, () -> deletePlaylist(user));
        utilizadorMenu.setHandler(8, () -> library(user));


        utilizadorMenu.run();
    }

    // MENU DE GESTÃO DAS PLAYLISTS PREMIUM_TOP
    public static void manageTopPlaylists(User user) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "📝 Playlists criadas por ti",
            "🤖 Playlists geradas automaticamente",
            "➕ Adicionar Playlist pública à biblioteca",
            "📋 Listar Playlists da biblioteca", 
            "❌ Remover Playlist",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists PREMIUM_TOP ===");

        utilizadorMenu.setHandler(1, () -> UserMadeMenu(user));
        utilizadorMenu.setHandler(2, () -> autoPlaylistsMenu(user));
        utilizadorMenu.setHandler(3, () -> addPlaylistToLibrary(user));
        utilizadorMenu.setHandler(4, () -> displayPlaylistsLibrary(user));
        utilizadorMenu.setHandler(5, () -> deletePlaylist(user));
        utilizadorMenu.setHandler(6, () -> library(user));

        utilizadorMenu.run();
    }

    // MENU DE GESTÃO DAS PLAYLISTS CRIADAS PELO UTILIZADOR
    public static void UserMadeMenu(User user) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Tocar Playlist",
            "📝 Criar Playlist",
            "➕ Adicionar Música à Playlist",
            "❌ Remover Música da Playlist",
            "📜 Listar Playlists criadas por ti",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists criadas por ti ===");

        utilizadorMenu.setHandler(1, () -> playUserMadePlaylist(user));
        utilizadorMenu.setHandler(2, () -> createPlaylist(user));
        utilizadorMenu.setHandler(3, () -> addSongPlaylist(user));
        utilizadorMenu.setHandler(4, () -> removeMusicFromPlaylist(user));
        utilizadorMenu.setHandler(5, () -> displayPlaylistsLibrary(user));
        utilizadorMenu.setHandler(6, () -> manageTopPlaylists(user));

        utilizadorMenu.run();
    }

    // ADICIONAR MÚSICA À PLAYLIST
    public static void addSongPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Música à Playlist ===");

        int playlistID;
        System.out.println("Digite o ID da Playlist (ou 0 para finalizar): ");
        String input = NewMenu.getScanner().nextLine().trim();

        try {
            Spotifum.validateInputNotEmpty(input);
            playlistID = Integer.parseInt(input);

            if (playlistID == 0) {
                System.out.println("Operação finalizada.\n");
                pauseForKeyPress();
                return;
            }

            if (!spotifum.getPlaylists().containsKey(playlistID)) {
                System.out.println("Erro: Playlist não encontrada.\n");
                pauseForKeyPress();
                return;
            }

            System.out.println("Playlist encontrada!");

            int songID;
            while (true) {
                System.out.print("Digite o ID da Música (ou 0 para finalizar): \n");
                input = NewMenu.getScanner().nextLine().trim();

                try {
                    Spotifum.validateInputNotEmpty(input);
                    songID = Integer.parseInt(input);

                    if (songID == 0) {
                        System.out.println("Operação finalizada.\n");
                        pauseForKeyPress();
                        return;
                    }

                    // Verifica se a música existe no sistema
                    Song song = spotifum.getSong(songID);
                    if (song == null) {
                        System.out.println("Erro: Música com o ID fornecido não encontrada no sistema.\n");
                        continue;
                    }

                    // Verifica se a música já está na playlist
                    Playlist playlist = spotifum.getPlaylist(playlistID);
                    if (playlist.getSong(songID) != null) {
                        System.out.println("Erro: A música já existe na playlist.");
                        pauseForKeyPress();
                        return;
                    }

                    // Adiciona a música à playlist
                    spotifum.addSongToPlaylist(user, playlistID, songID);
                    System.out.println("Música adicionada à Playlist com sucesso!\n");
                    pauseForKeyPress();
                    return;

                } catch (NumberFormatException e) {
                    System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.\n");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // REMOVER MÚSICA DA PLAYLIST
    public static void removeMusicFromPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Remover Música da Playlist ===");

        int playlistID;
        System.out.println("Digite o ID da Playlist (ou 0 para finalizar): ");
        String input = NewMenu.getScanner().nextLine().trim();
        playlistID = Integer.parseInt(input);
        try {
            Spotifum.validateInputNotEmpty(input);
            if (playlistID == 0) {
                System.out.println("Operação finalizada.\n");
                pauseForKeyPress();
                return;
            }
            else if (spotifum.getPlaylists().containsKey(playlistID)) {
                System.out.println("Playlist encontrada!");
            } 
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
        }

        int songID;
        while (true) {
            System.out.println("Digite o ID da Música para remover (ou 0 para finalizar): ");
            input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                songID = Integer.parseInt(input);
                if (songID == 0) {
                    System.out.println("Operação finalizada.\n");
                    pauseForKeyPress();
                    return;
                }
                else if(spotifum.isSongInPlaylist(songID, playlistID)){
                    spotifum.removeSongFromPlaylist(user, playlistID, songID);
                    System.out.println("Música removida da Playlist com sucesso!\n");
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // MENU DE GESTÃO DAS PLAYLISTS GERADAS AUTOMATICAMENTE
    public static void autoPlaylistsMenu(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Tocar Playlist gerada automaticamente",
            "➕ Gerar Playlists automaticamente",
            "📜 Listar Playlists geradas automaticamente",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists geradas automaticamente ===");

        utilizadorMenu.setHandler(1, () -> playAutoPlaylist(user));
        utilizadorMenu.setHandler(2, () -> generatePlaylistMenu(user));
        utilizadorMenu.setHandler(3, () -> displayGeneratedPlaylists(user));
        utilizadorMenu.setHandler(4, () -> manageTopPlaylists(user));

        utilizadorMenu.run();
    }


    // Listar Playlists geradas automaticamente
    public static void displayGeneratedPlaylists(User user) {
        cleanConsole();
        List<AutomaticallyGeneratedPlaylist> autoPlaylists = user.getLibrary().getAutoPlaylists();
    
        if (autoPlaylists.isEmpty()) {
            System.out.println("Nenhuma playlist gerada automaticamente encontrada.");
            pauseForKeyPress();
            return;
        }
    
        System.out.println("=== Playlists Geradas Automaticamente ===");
        for (int i = 0; i < autoPlaylists.size(); i++) {
            AutomaticallyGeneratedPlaylist p = autoPlaylists.get(i);
            String info = p.getName() + " (" + p.getPlaylistType() + ")";
            int totalDuration = p.getTotalDuration();
            int min = totalDuration / 60;
            int sec = totalDuration % 60;
            info += String.format(" [Duração Total: %d:%02d]", min, sec);
            System.out.println((i + 1) + " - " + info);
        }
    
        System.out.println("0 - Voltar");
        System.out.print("Selecione uma playlist para ver as músicas (ou 0 para voltar): ");
    
        int escolha = -1;
        try {
            escolha = Integer.parseInt(NewMenu.getScanner().nextLine().trim());
        } catch (Exception e) {
            escolha = -1;
        }
    
        if (escolha == 0) {
            return;
        }
    
        if (escolha < 1 || escolha > autoPlaylists.size()) {
            System.out.println("Opção inválida!");
            pauseForKeyPress();
            return;
        }
    
        AutomaticallyGeneratedPlaylist selecionada = autoPlaylists.get(escolha - 1);
        cleanConsole();
        System.out.println("=== Músicas da Playlist: " + selecionada.getName() + " ===");
        if (selecionada.getSongs().isEmpty()) {
            System.out.println("Esta playlist não tem músicas.");
        } else {
            selecionada.getSongs().values().forEach(song -> {
                System.out.println(song.getDescription());
            });
        }
        pauseForKeyPress();
    }


    // Gerar playlist Menu
    public static void generatePlaylistMenu(User user) {
        cleanConsole();
        String[] gerarOpcoes = {
            "➕ Gerar Playlist de Músicas Favoritas",
            "➕ Gerar Playlist de Preferências",
            "➕ Gerar Playlist de Preferências com um determinado tempo total",
            "➕ Gerar Playlist de um determinado género com um determinado tempo total",
            "➕ Gerar Playlist de Preferências para músicas Explícitas",
            "🔙 Voltar"
        };
    
        NewMenu gerarMenu = new NewMenu(gerarOpcoes, "=== Gerar Playlist gerada automaticamente ===");
    
        gerarMenu.setHandler(1, () -> {
            int id = spotifum.getPlaylists().size() + 1;
            int avg = user.averageMusicStreams();
            AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist()
                .generatePlaylistFavouriteSongs(id, user, avg);
            user.getLibrary().addOrReplaceAutoPlaylist(playlist);
            spotifum.addPlaylist(playlist);
            System.out.println("Playlist de músicas favoritas gerada e adicionada à biblioteca!");
            pauseForKeyPress();
        });
    
        gerarMenu.setHandler(2, () -> {
            int id = spotifum.getPlaylists().size() + 1;
            AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist()
                .generatePlaylistSongsPreferences(id, user, spotifum.getSongs());
            user.getLibrary().addOrReplaceAutoPlaylist(playlist);
            spotifum.addPlaylist(playlist);
            System.out.println("Playlist de preferências gerada e adicionada à biblioteca!");
            pauseForKeyPress();
        });
    
        gerarMenu.setHandler(3, () -> {
            System.out.print("Tempo máximo da playlist (MM:SS): ");
            String tempoInput = NewMenu.getScanner().nextLine().trim();
            int maxTime = parseTimeInput(tempoInput);
            if (maxTime == -1) {
                autoPlaylistsMenu(user);
                return;
            }
            int id = spotifum.getPlaylists().size() + 1;
            AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist()
                .generatePlaylistMaxTimePreferencesSongs(id, user, maxTime, spotifum.getSongs());
            user.getLibrary().addOrReplaceAutoPlaylist(playlist);
            spotifum.addPlaylist(playlist);
            System.out.println("Playlist de preferências (tempo máximo) gerada e adicionada à biblioteca!");
            pauseForKeyPress();
        });
    
        gerarMenu.setHandler(4, () -> {
            System.out.print("Escolha o género (POP, ROCK, JAZZ, CLASSICAL, HIP_HOP, COUNTRY, ELECTRONIC, REGGAE, BLUES, FOLK): ");
            String genreStr = NewMenu.getScanner().nextLine().trim();
            Song.Genre genre;
            try {
                genre = Song.stringToGenre(genreStr);
            } catch (Exception e) {
                System.out.println("Género inválido!");
                pauseForKeyPress();
                autoPlaylistsMenu(user);
                return;
            }
            System.out.print("Tempo máximo da playlist (MM:SS): ");
            String tempoInput = NewMenu.getScanner().nextLine().trim();
            int maxTime = parseTimeInput(tempoInput);
            if (maxTime == -1) {
                autoPlaylistsMenu(user);
                return;
            }
            int id = spotifum.getPlaylists().size() + 1;
            int avg = user.averageMusicStreams();
            AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist()
                .generatePlaylistMaxTimeGenreSongs(spotifum.getSongs(), id, user, avg, maxTime, genre);
            user.getLibrary().addOrReplaceAutoPlaylist(playlist);
            spotifum.addPlaylist(playlist);
            System.out.println("Playlist de género " + Song.genreToString(genre) + " gerada e adicionada à biblioteca!");
            pauseForKeyPress();
        });
    
        gerarMenu.setHandler(5, () -> {
            int id = spotifum.getPlaylists().size() + 1;
            AutomaticallyGeneratedPlaylist playlist = new AutomaticallyGeneratedPlaylist()
                .generatePlaylistExplicitPreferencesSongs(id, user, spotifum.getSongs());
            user.getLibrary().addOrReplaceAutoPlaylist(playlist);
            spotifum.addPlaylist(playlist);
            System.out.println("Playlist de músicas explícitas favoritas gerada e adicionada à biblioteca!");
            pauseForKeyPress();
        });
    
        gerarMenu.setHandler(6, () -> autoPlaylistsMenu(user));
    
        gerarMenu.run();
    }


    // Função auxiliar
    private static int parseTimeInput(String tempoInput) {
        try {
            String[] parts = tempoInput.split(":");
            if (parts.length != 2) throw new IllegalArgumentException();
            int minutos = Integer.parseInt(parts[0]);
            int segundos = Integer.parseInt(parts[1]);
            if (minutos < 0 || segundos < 0 || segundos >= 60) throw new IllegalArgumentException();
            return minutos * 60 + segundos;
        } catch (Exception e) {
            System.out.println("Formato inválido! Use MM:SS (ex: 10:30)");
            pauseForKeyPress();
            return -1; // Indica erro
        }
    }


    // 


    // MENU DO ADMINISTRADOR
    public static void menuAdmin() {
        cleanConsole();
        String[] opcoesAdmin = {
                "🎵 Listar Músicas",
                "📋 Listar Playlists",
                "👤 Listar Utilizadores",
                "❌ Remover Utilizadores",
                "📀 Gerir Álbums",
                "📊 Estatísticas",
                "🔙 Log out"
        };

        NewMenu adminMenu = new NewMenu(opcoesAdmin, "=== Menu Admin ===");

        adminMenu.setHandler(1, App::displayMusics);
        adminMenu.setHandler(2, () -> displayPlaylistsLibrary(spotifum.getUser("admin")));
        adminMenu.setHandler(3, App::displayUsers);
        adminMenu.setHandler(4, App::removeUsers);
        adminMenu.setHandler(5, App::menuAlbum);
        adminMenu.setHandler(6, App::menuStatistics);
        adminMenu.setHandler(7, App::menuInicial);

        adminMenu.run();
    }

    // LISTAR MÚSICAS
    public static void displayMusics() {
        cleanConsole();
        System.out.println("=== Lista de Músicas ===");
        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.\n");
            pauseForKeyPress();
        } else {
            spotifum.getSongs().forEach((id, song) -> {
                System.out.println(song.getDescription());
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
        }
    }

    // LISTAR UTILIZADORES
    public static void displayUsers() {
        cleanConsole();
        System.out.println("=== Lista de Utilizadores ===");
        if (spotifum.getUsers().isEmpty()) {
            System.out.println("Nenhum utilizador encontrado.\n");
            pauseForKeyPress();
        } else {
            spotifum.getUsers().forEach((username, user) -> {
                System.out.print(user.getProfileDetails().toString());
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
        }
    }

    // REMOVER UTILIZADORES
    public static void removeUsers() {
        while(true){
            cleanConsole();
            System.out.println("=== Remover Utilizadores ===");
    
            if (spotifum.getUsers().isEmpty()) {
                System.out.println("Nenhum utilizador encontrado.\n");
                pauseForKeyPress();
                break;
            }
    
            System.out.print("Digite o nome de utilizador para remover (ou 0 para finalizar): ");
            String username = NewMenu.getScanner().nextLine().trim();
    
            if(username.equals("0")){
                System.out.println("\nOperação cancelada.\n");
                pauseForKeyPress();
                break;
            }
    
            try {
                // Chama a função de Spotifum para remover o utilizador
                spotifum.removeUserByUsername(username);
                System.out.println("Utilizador removido com sucesso!\n");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
    
            pauseForKeyPress();
        }
    }

    // MENU DE GESTÃO DE ÁLBUNS
    public static void menuAlbum() {
        cleanConsole();
        String[] opcoesAlbum = {
                "➕ Adicionar Música a Álbum",
                "📀 Criar Álbum",
                "❌ Remover Álbum",
                "📜 Listar Álbuns",
                "🔙 Voltar"
        };

        NewMenu albumMenu = new NewMenu(opcoesAlbum, "=== Menu Álbum ===");
        User admin = spotifum.getUser("admin");

        albumMenu.setHandler(1, App::addMusicToAlbum);
        albumMenu.setHandler(2, App::createAlbum);
        albumMenu.setHandler(3, () -> removeAlbum(admin));
        albumMenu.setHandler(4, () -> displayLibraryAlbums(admin));
        albumMenu.setHandler(5, App::menuAdmin);

        albumMenu.run();
    }

    // ADICIONAR MÚSICA A ÁLBUM
    public static void addMusicToAlbum() {
        cleanConsole();
        System.out.println("=== Adicionar Música a Álbum ===");

        int albumID = 0;
        while (true) {
            System.out.println("Digite o ID do álbum: ");
            String input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                albumID = Integer.parseInt(input);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        System.out.println("Digite o nome da música: ");
        String songName = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite a letra da música: ");
        String lyrics = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite a notação musical: ");
        String musicNotation = NewMenu.getScanner().nextLine().trim();

        System.out.print("Digite o género da música: ");
        String genreString = NewMenu.getScanner().nextLine().trim();

        System.out.println("Digite se é uma música explícita(1), multimédia(2) ou normal(3): ");
        String typeInput = NewMenu.getScanner().nextLine().trim();

        String multimediaContent = "";
        int type = 0;


        if(typeInput.equals("1")) {
            type = 1;
        } else if(typeInput.equals("2")) {
            type = 2;
            System.out.println("Digite o conteúdo multimédia: ");
            multimediaContent = NewMenu.getScanner().nextLine().trim();
        } else if (typeInput.equals("3")) {
            type = 3;
        } else {
            System.out.println("Tipo inválido. Por favor, insira 1, 2 ou 3.");
            return;
            
        }
    
        int duration = 0;
        while (true) {
            System.out.print("Digite a duração da música (em segundos): ");
            String input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                duration = Integer.parseInt(input);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        try {
            // Chama a função de Spotifum para adicionar a música ao álbum
            spotifum.addSongToAlbum(albumID, songName, artistName, publisher, lyrics, musicNotation, genreString, duration, multimediaContent, type);
            System.out.println("Música adicionada ao álbum com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        pauseForKeyPress();
    }

    // CRIAR ÁLBUM
    public static void createAlbum() {
        cleanConsole();
        System.out.println("=== Criar Álbum ===");
    
        System.out.println("Digite o título do álbum: ");
        String title = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine().trim();
    
        System.out.println("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine().trim();

        int year = 0;
        while (true) {
            System.out.println("Digite o ano de lançamento: ");
            String input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                year = Integer.parseInt(input);
                if (year <= 0) {
                    throw new IllegalArgumentException(
                            "Erro: Ano de lançamento inválido. Por favor, insira um ano válido.");
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        try {
            // Chama a função de Spotifum para criar o álbum
            spotifum.createAlbum(title, artistName, publisher, year);
            System.out.println("Álbum criado com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        pauseForKeyPress();
    }

    // REMOVER ÁLBUM
    public static void removeAlbum(User user) {
        cleanConsole();
        System.out.println("=== Remover Álbum ===");

        while (true) {
            System.out.println("Digite o ID do álbum para remover (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input);
                int albumID = Integer.parseInt(input);

                if (albumID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                if (user.getUsername().equals("admin")) {
                    // Chama a função de Spotifum para remover o álbum do sistema
                    spotifum.removeAlbumFromSystem(albumID);
                    System.out.println("Álbum e todas as músicas associadas foram removidos com sucesso!\n");
                } else {
                    // Chama a função de Spotifum para remover o álbum da biblioteca do usuário
                    spotifum.removeAlbumFromLibrary(user, albumID);
                    System.out.println("Álbum removido da sua biblioteca com sucesso!\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        pauseForKeyPress();
    }

    public static void playAlbum(User currentUser) {
        cleanConsole();
        try {
            System.out.println("Álbuns disponíveis na biblioteca:");
            List<Album> albumsLibrary = currentUser.getLibrary().getAlbums();
            if (albumsLibrary.isEmpty()) {
                System.out.println("Nenhum álbum encontrado na biblioteca.\n");
                pauseForKeyPress();
                return;
            }
            albumsLibrary.forEach(album -> {
                System.out.println(album.getDescription());
                System.out.println("--------------------------\n");
            });
            System.out.println("Digite o ID do álbum para tocar (ou 0 para finalizar): \n");
            String input = NewMenu.getScanner().nextLine().trim();
            Spotifum.validateInputNotEmpty(input);
            int albumID = Integer.parseInt(input);

            if (albumID == 0) {
                System.out.println("Operação finalizada.\n");
                pauseForKeyPress();
                return;
            }

            Album album = currentUser.getLibrary().getAlbumById(albumID);
            if (album == null) {
                System.out.println("Álbum não encontrado.\n");
                return;
            }
            List<Song> playlistQueue = new ArrayList<>(album.getSongs().values());

            if (playlistQueue.isEmpty()) {
                System.out.println("Nenhuma música encontrada neste álbum.\n");
                return;
            }
            int queueNumber = 0;
            boolean shuffle = false;
            List<String> queue = album.play(currentUser);
            while (true) {
                cleanConsole();
                System.out.printf("=== A Tocar Álbum %s ===\n", album.getTitle());
                System.out.println("Modo shuffle " + (shuffle ? "ativado" : "desativado") + ".");

                // Verifica se o índice está dentro dos limites
                if (queueNumber < 0) {
                    queueNumber = 0;
                } else if (queueNumber >= playlistQueue.size()) {
                    System.out.println("Fim do álbum.");
                    break;
                }

                Song currentSong = playlistQueue.get(queueNumber);
                System.out.println(queue.get(queueNumber));
                System.out.println("Música " + (queueNumber + 1) + " de " + playlistQueue.size() + "\n");

                int control = musicInputController(currentSong, currentUser);
                if (control == 0) {
                    break;
                } else if (control == 1) {
                    if (!shuffle) {
                        queueNumber++;
                        if (queueNumber >= album.getSongCount()) {
                            System.out.println("Fim do álbum.");
                            queueNumber = album.getSongCount() - 1; // Garante que fique na última música
                        }
                    } 
                    else if (shuffle && queueNumber >= album.getSongCount() - 1) {
                        System.out.println("Fim do álbum.");
                        queueNumber = album.getSongCount() - 1; // Garante que fique na última música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(queueNumber + 1, album.getSongCount());
                    }
                } else if (control == 2) {
                    if (!shuffle) {
                        queueNumber--;
                        if (queueNumber < 0) {
                            System.out.println("Início do álbum.");
                            queueNumber = 0; // Garante que fique na primeira música
                        }
                    } 
                    else if (shuffle && queueNumber <=1) {
                        System.out.println("Início do álbum.");
                        queueNumber = 0; // Garante que fique na primeira música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber);
                    }
                } else if (control == 3) {
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(0, album.getSongCount());
                } else if (control == 4) {
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(queueNumber+1, album.getSongCount());
                    if (queueNumber >= album.getSongCount()) {
                        System.out.println("Fim do álbum.");
                        queueNumber = album.getSongCount() - 1; // Garante que fique na última música
                    }
                } else if (control == 5) {
                    shuffle = !shuffle;
                    if (queueNumber == 0) {
                        System.out.println("Início do álbum.");
                        queueNumber = 0; // Garante que fique na primeira música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber); // Garante que o índice seja válido
                    }
                } else if (control >= 10 && control <= album.getSongCount() * 10) {
                    queueNumber = (control / 10) - 1;
                    if (queueNumber < 0) {
                        queueNumber = 0; // Garante que fique na primeira música
                    } else if (queueNumber >= album.getSongCount()) {
                        queueNumber = album.getSongCount() - 1; // Garante que fique na última música
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    // LISTAR ÁLBUNS
    public static void displayLibraryAlbums(User user) {
        cleanConsole();
        System.out.println("=== Lista de Álbuns ===");

        // Obtém os álbuns para o usuário atual
        List<Album> albums = spotifum.getAlbumsForUser(user);

        if (albums.isEmpty()) {
            System.out.println("Nenhum álbum encontrado.\n");
        } else {
            albums.forEach(album -> {
                System.out.println(album.getDescription());
                System.out.println("--------------------------");
            });
        }

        pauseForKeyPress();
    }

    // ADICIONAR ÁLBUM À BIBLIOTECA
    public static void addAlbumToLibrary(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Álbum à Biblioteca ===");

        while (true) {
            System.out.println("Digite o ID do álbum para adicionar à biblioteca (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco

            try {
                Spotifum.validateInputNotEmpty(input); // Verifica se a entrada não está vazia
                int albumID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (albumID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                // Chama a função de Spotifum para adicionar o álbum à biblioteca
                spotifum.addAlbumToLibrary(user, albumID);
                System.out.println(
                        "Álbum adicionado à biblioteca do utilizador '" + user.getUsername() + "' com sucesso!\n");
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.\n");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        pauseForKeyPress();
    }


    // REMOVER PLAYLIST
    public static void deletePlaylist(User user) {
        cleanConsole();
        System.out.println("=== Remover Playlist ===");

        while (true) {
            System.out.println("Digite o ID da playlist para remover (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e removes espaços em branco

            try {
                Spotifum.validateInputNotEmpty(input);
                int playlistID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                // Chama a função de Spotifum para remover a playlist
                spotifum.removePlaylistFromSystem(playlistID);
                System.out.println("Playlist removida com sucesso do sistema e das bibliotecas dos utilizadores!\n");
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.\n");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        pauseForKeyPress();
    }


    // LISTAR PLAYLISTS PÚBLICAS
    public static void displayPublicsPlaylists() {
        cleanConsole();
        System.out.println("=== Lista de Playlists Públicas ===");
    
        // Obtém as playlists públicas
        HashMap<Integer, Playlist> playlists = spotifum.getPublicPlaylists();
    
        if (playlists.isEmpty()) {
            System.out.println("Nenhuma playlist pública encontrada.\n");
        } else {
            playlists.forEach((id, playlist) -> {
                System.out.println(playlist.getPlaylistDetails().toString());
                System.out.println("--------------------------");
            });
        }
    
        pauseForKeyPress();
    }


    // LISTAR AS PLAYLISTS DAS BIBLIOTECAS
    public static void displayPlaylistsLibrary(User user) {
        cleanConsole();
        System.out.println("=== Lista de Playlists ===\n");

        // Obtém as playlists relevantes para o usuário
        List<Playlist> playlists = spotifum.getPlaylistsForUser(user);
    
        if (playlists.isEmpty()) {
            System.out.println("Nenhuma playlist encontrada.\n");
        } else {
            playlists.forEach(playlist -> {
                System.out.println(playlist.getPlaylistDetails().toString());
                System.out.println("--------------------------");
            });
            while (true) {
                System.out.println("Digite o ID de uma playlist para visualizar suas músicas (ou 0 para finalizar): ");
                String input = NewMenu.getScanner().nextLine().trim();
    
                try {
                    Spotifum.validateInputNotEmpty(input);
                    int playlistID = Integer.parseInt(input);
    
                    if (playlistID == 0) {
                        System.out.println("Operação finalizada.\n");
                        break;
                    }
    
                    boolean playlistExists = playlists.stream().anyMatch(playlist -> playlist.getId() == playlistID);
                    if (!playlistExists) {
                        System.out.println("Erro: O ID fornecido não corresponde a nenhuma playlist listada.");
                        continue;
                    }

                    // Obtém as músicas da playlist pública
                    List<Song> songs = spotifum.getSongsFromPlaylist(playlistID, user.getUsername());
    
                    if (songs.isEmpty()) {
                        System.out.println("Nenhuma música encontrada nesta playlist.\n");
                    } else {
                        System.out.println("=== Músicas da Playlist ===");
                        songs.forEach(song -> {
                            System.out.println(song.getDescription());
                            System.out.println("--------------------------");
                        });
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    
        pauseForKeyPress();
    }


    public static void playUserMadePlaylist(User currentUser) {
        cleanConsole();
        try {
            System.out.println("Playlists disponíveis na biblioteca:");
            List<UserMadePlaylist> userMadePlaylistsLibrary = spotifum.getUserMadePlaylistsForUser(currentUser);
            if (userMadePlaylistsLibrary.isEmpty()) {
                System.out.println("Nenhuma playlist criada por si encontrada na biblioteca.\n");
                pauseForKeyPress();
                return;
            }
            userMadePlaylistsLibrary.forEach(playlist -> {
                System.out.println(playlist.getDescription());
                System.out.println("--------------------------\n");
            });
            System.out.println("Digite o ID da playlist para tocar (ou 0 para finalizar): \n");
            String input = NewMenu.getScanner().nextLine().trim();
            Spotifum.validateInputNotEmpty(input);
            int playlistID = Integer.parseInt(input);

            if (playlistID == 0) {
                System.out.println("Operação finalizada.\n");
                pauseForKeyPress();
                return;
            }

            UserMadePlaylist userMadePlaylist = spotifum.getUserMadePlaylistById(playlistID, currentUser);
            if (userMadePlaylist == null) {
                System.out.println("Playlist não encontrada.\n");
                return;
            }
            LinkedHashMap<Integer, Song> songsPlaylist = userMadePlaylist.getSongs();
            List<Song> playlistQueue = new ArrayList<>(songsPlaylist.values());
            if (playlistQueue.isEmpty()) {
                System.out.println("Nenhuma música encontrada nesta playlist.\n");
                return;
            }
            int queueNumber = 0;
            boolean shuffle = false;
            List<String> queue = userMadePlaylist.play(currentUser);
            while (true) {
                cleanConsole();
                System.out.printf("=== A Tocar Playlist %s ===\n", userMadePlaylist.getName());
                System.out.println("Modo shuffle " + (shuffle ? "ativado" : "desativado") + ".");

                // Garante que o índice não ultrapasse os limites
                if (queueNumber < 0) {
                    queueNumber = 0;
                } else if (queueNumber >= playlistQueue.size()) {
                    System.out.println("Fim da playlist.");
                    queueNumber = playlistQueue.size() - 1; // Fica na última música
                }

                Song currentSong = playlistQueue.get(queueNumber);
                System.out.println(queue.get(queueNumber));
                System.out.println("Música " + (queueNumber + 1) + " de " + playlistQueue.size() + "\n");

                int control = musicInputController(currentSong, currentUser);
                if (control == 0) {
                    break;
                } else if (control == 1) { // Próxima música
                    if (!shuffle) {
                        queueNumber++;
                        if (queueNumber >= playlistQueue.size()) {
                            System.out.println("Fim da playlist.");
                            queueNumber = playlistQueue.size() - 1; // Fica na última música
                        }
                    } 
                    else if (shuffle && queueNumber >= playlistQueue.size() - 1) {
                        System.out.println("Fim da playlist.");
                        queueNumber = playlistQueue.size() - 1; // Fica na última música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(queueNumber + 1, playlistQueue.size());
                    }
                } else if (control == 2) { // Música anterior
                    if (!shuffle) {
                        queueNumber--;
                        if (queueNumber < 0) {
                            System.out.println("Início da playlist.");
                            queueNumber = 0; // Fica na primeira música
                        }
                    } 
                    else if (shuffle && queueNumber <=1) {
                        System.out.println("Início da playlist.");
                        queueNumber = 0; // Fica na primeira música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber);
                    }
                } else if (control == 3) { // Ativar/desativar shuffle
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(0, playlistQueue.size());
                } else if (control == 4) { // Próxima música em shuffle
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(queueNumber + 1, playlistQueue.size());
                    if (queueNumber >= playlistQueue.size()) {
                        System.out.println("Fim da playlist.");
                        queueNumber = playlistQueue.size() - 1; // Fica na última música
                    }
                } else if (control == 5) { // Música anterior em shuffle
                    shuffle = !shuffle;
                    if (queueNumber == 0) {
                        System.out.println("Início da playlist.");
                        queueNumber = 0; // Fica na primeira música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber);
                    }
                } else if (control >= 10 && control <= playlistQueue.size() * 10) { // Seleção direta de música
                    queueNumber = (control / 10) - 1;
                    if (queueNumber < 0) {
                        queueNumber = 0; // Fica na primeira música
                    } else if (queueNumber >= playlistQueue.size()) {
                        queueNumber = playlistQueue.size() - 1; // Fica na última música
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void playAutoPlaylist(User currentUser) {
        cleanConsole();
        try {
            System.out.println("Playlists disponíveis na biblioteca:");
            List<AutomaticallyGeneratedPlaylist> autoPlaylistsLibrary = spotifum.getAutoPlaylistsForUser(currentUser);
            if (autoPlaylistsLibrary.isEmpty()) {
                System.out.println("Nenhuma playlist criada por si encontrada na biblioteca.\n");
                pauseForKeyPress();
                return;
            }
            autoPlaylistsLibrary.forEach(playlist -> {
                System.out.println(playlist.getDescription());
                System.out.println("--------------------------\n");
            });
            System.out.println("Digite o ID da playlist para tocar (ou 0 para finalizar): \n");
            String input = NewMenu.getScanner().nextLine().trim();
            Spotifum.validateInputNotEmpty(input);
            int playlistID = Integer.parseInt(input);

            if (playlistID == 0) {
                System.out.println("Operação finalizada.\n");
                pauseForKeyPress();
                return;
            }

            AutomaticallyGeneratedPlaylist autoPlaylist = spotifum.getAutoPlaylistById(playlistID, currentUser);
            if (autoPlaylist == null) {
                System.out.println("Playlist não encontrada.\n");
                pauseForKeyPress();
                return;
            }
            LinkedHashMap<Integer, Song> songsPlaylist = autoPlaylist.getSongs();
            List<Song> playlistQueue = new ArrayList<>(songsPlaylist.values());
            if (playlistQueue.isEmpty()) {
                System.out.println("Nenhuma música encontrada nesta playlist.\n");
                pauseForKeyPress();
                return;
            }
            int queueNumber = 0;
            boolean shuffle = false;
            List<String> queue = autoPlaylist.play(currentUser);
            while (true) {
                cleanConsole();
                System.out.printf("=== A Tocar Playlist %s ===\n", autoPlaylist.getName());
                System.out.println("Modo shuffle " + (shuffle ? "ativado" : "desativado") + ".");
                System.out.printf(queue.get(queueNumber));

                // Garante que o índice não ultrapasse os limites
                if (queueNumber < 0) {
                    queueNumber = 0;
                } else if (queueNumber >= playlistQueue.size()) {
                    System.out.println("Fim da playlist.");
                    queueNumber = playlistQueue.size() - 1; // Fica na última música
                }

                Song currentSong = playlistQueue.get(queueNumber);
                System.out.println("Música " + (queueNumber + 1) + " de " + playlistQueue.size() + "\n");

                int control = musicInputController(currentSong, currentUser);
                if (control == 0) {
                    break;
                } else if (control == 1) { // Próxima música
                    if (!shuffle) {
                        queueNumber++;
                        if (queueNumber >= playlistQueue.size()) {
                            System.out.println("Fim da playlist.");
                            queueNumber = playlistQueue.size() - 1; // Fica na última música
                        }
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(queueNumber + 1, playlistQueue.size());
                    }
                } else if (control == 2) { // Música anterior
                    if (!shuffle) {
                        queueNumber--;
                        if (queueNumber < 0) {
                            System.out.println("Início da playlist.");
                            queueNumber = 0; // Fica na primeira música
                        }
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber);
                    }
                } else if (control == 3) { // Ativar/desativar shuffle
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(0, playlistQueue.size());
                } else if (control == 4) { // Próxima música em shuffle
                    shuffle = !shuffle;
                    queueNumber = ThreadLocalRandom.current().nextInt(queueNumber + 1, playlistQueue.size());
                    if (queueNumber >= playlistQueue.size()) {
                        System.out.println("Fim da playlist.");
                        queueNumber = playlistQueue.size() - 1; // Fica na última música
                    }
                } else if (control == 5) { // Música anterior em shuffle
                    shuffle = !shuffle;
                    if (queueNumber == 0) {
                        System.out.println("Início da playlist.");
                        queueNumber = 0; // Fica na primeira música
                    } else {
                        queueNumber = ThreadLocalRandom.current().nextInt(0, queueNumber);
                    }
                } else if (control >= 10 && control <= playlistQueue.size() * 10) { // Seleção direta de música
                    queueNumber = (control / 10) - 1;
                    if (queueNumber < 0) {
                        queueNumber = 0; // Fica na primeira música
                    } else if (queueNumber >= playlistQueue.size()) {
                        queueNumber = playlistQueue.size() - 1; // Fica na última música
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
    
    // CRIAR E ADICIONAR PLAYLIST
    public static void createPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Criar Playlist ===");
    
        // Solicita o nome da playlist
        System.out.println("Digite o nome da playlist: ");
        String playlistName = NewMenu.getScanner().nextLine().trim();
        cleanConsole();
    
        Playlist.PlaylistPrivacy privacy;
    
        // Verifica o plano do utilizador
        if (user.getPlan() instanceof PremiumTopPlan) {
            System.out.println("Escolha a privacidade da playlist:");
            System.out.println("1 - Pública");
            System.out.println("2 - Privada");
            int privacyOption = Integer.parseInt(NewMenu.getScanner().nextLine());
            cleanConsole();
        
            try {
                privacy = spotifum.determinePlaylistPrivacy(privacyOption);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                pauseForKeyPress();
                return;
            }
        } else {
            System.out.println("Utilizadores com plano PREMIUM_BASE só podem criar playlists privadas.\n");
            privacy = Playlist.PlaylistPrivacy.PRIVATE;
        }
    
        try {
            // Chama a função de Spotifum para criar a playlist com uma lista vazia de músicas
            spotifum.createPlaylist(user, playlistName, privacy);
            System.out.println("Playlist criada com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
    }

    // ADICIONAR PLAYLIST
    public static void addPlaylistToLibrary(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Playlist à Biblioteca ===");

        while (true) {
            System.out.println("Digite o ID da playlist para adicionar à biblioteca (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e removes espaços em branco

            try {
                Spotifum.validateInputNotEmpty(input);
                int playlistID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                // Chama a função de Spotifum para adicionar a playlist à biblioteca
                spotifum.addPlaylistToLibrary(user, playlistID);
                System.out.println("Playlist pública adicionada à biblioteca com sucesso!\n");
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.\n");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        pauseForKeyPress();
    }

    // ESTATÍSTICAS
    public static void menuStatistics() {
        cleanConsole();
        String[] opcoesEstatisticas = {
            "Música mais reproduzida",
            "Intérprete mais escutado",
            "Utilizador que mais músicas ouviu num período ou desde sempre",
            "Utilizador com mais pontos",
            "Tipo de música mais reproduzida",
            "Quantidade de playlists públicas",
            "Utilizador com mais playlists",
            "🔙 Voltar"
        };

        NewMenu estatisticasMenu = new NewMenu(opcoesEstatisticas, "=== Estatísticas ===");

        estatisticasMenu.setHandler(1, () -> {
            Song song = spotifum.query1();
            System.out.println(
                    "Música mais reproduzida: " + (song != null ? song.getTitle() : "Nenhuma música encontrada."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(2, () -> {
            Artist artist = spotifum.query2();
            System.out.println("Intérprete mais escutado: "
                    + (artist != null ? artist.getName() : "Nenhum intérprete encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(3, () -> {
            System.out.print("Insira Data de início (AAAA-MM-DDTHH:MM) ou ENTER para desde sempre: ");
            String startInput = NewMenu.getScanner().nextLine().trim();
            System.out.print("Insira Data de fim (AAAA-MM-DDTHH:MM) ou ENTER para até agora: ");
            String endInput = NewMenu.getScanner().nextLine().trim();

            java.time.LocalDateTime startDate = null;
            java.time.LocalDateTime endDate = null;
            try {
                if (!startInput.isEmpty()) {
                    startDate = java.time.LocalDateTime.parse(startInput.replace(" ", "T"));
                }
                if (!endInput.isEmpty()) {
                    endDate = java.time.LocalDateTime.parse(endInput.replace(" ", "T"));
                }
            } catch (Exception e) {
                System.out.println("Formato de data inválido! Use AAAA-MM-DD HH:MM ou deixar vazio.");
                pauseForKeyPress();
                return;
            }

            User user = spotifum.query3(startDate, endDate);
            System.out.println("Utilizador que mais músicas ouviu: " + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(4, () -> {
            User user = spotifum.query4();
            System.out.println("Utilizador com mais pontos: "
                    + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(5, () -> {
            String genre = spotifum.query5();
            System.out
                    .println("Tipo de música mais reproduzida: " + (genre != null ? genre : "Nenhum tipo encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(6, () -> {
            long count = spotifum.query6();
            System.out.println("Quantidade de playlists públicas: " + count);
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(7, () -> {
            User user = spotifum.query7();
            System.out.println("Utilizador com mais playlists: "
                    + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(8, App::menuAdmin);

        estatisticasMenu.run();
    }

    public static void playRandomSong(User currentUser) {
        try {
            while (true) {
                cleanConsole();
                System.out.println("=== A Tocar Músicas Em Shuffle ===");
                Song randomSong = spotifum.chooseRandomSong();
                List<String> playOutput = randomSong.play(currentUser);
                playOutput.forEach(System.out::println);

                if (musicInputController(randomSong, currentUser) == 0) {
                    break;
                }
            }
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void cleanConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                // Comando para limpar o console no Windows
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                // Comando para limpar o console no Linux/Mac
                new ProcessBuilder("clear").inheritIO().start().waitFor();
            }
        } catch (IOException e) {
            System.out.println("Não foi possível limpar a consola.");
        } catch (InterruptedException e) {
            System.out.println("Não foi possível limpar a consola.");
        }
    }

    // Método auxiliar para pausar a execução até o usuário pressionar Enter
    public static void pauseForKeyPress() {
        System.out.println("Pressione Enter para voltar ao menu.");
        try {
            int key;
            do {
                key = System.in.read();
            } while (key != '\n' && key != '\r');
        } catch (IOException e) {
            System.out.println("Erro ao aguardar entrada do usuário.");
        }
    }

    public static int musicInputController(Song song, User currentUser) {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String prompt = "Pressione 'P' + Enter para pular a música.\n";
        if (currentUser.getPlan().allowsSkippingBackward()) {
            prompt += "Pressione 'R' + Enter para retroceder a música.\n" +
                    "Digite o ID da música que deseja tocar + Enter.\n";
        }
        if (currentUser.getPlan().allowsEnableOrDisableShuffle()) {
            prompt += "Pressione 'S' + Enter para ativar/desativar o modo shuffle.\n";
        }
        prompt += "Pressione Enter para voltar ao menu.";
        System.out.println(prompt);

        int returnValue = 1;
        long songDurationMillis = song.getDurationSeconds() * 1000L; // Convert duration to milliseconds
        long startTime = System.currentTimeMillis();

        try {
            while (System.currentTimeMillis() - startTime < songDurationMillis) {
                if (br.ready()) {
                    String line = br.readLine();
                    line = line.trim();
                    if (line.equalsIgnoreCase("S") && currentUser.getPlan().allowsEnableOrDisableShuffle()) {
                        returnValue = 3;
                        System.out.println("Modo shuffle ativado/desativado.\n");
                        System.out.print("\033[1A\033[2K");
                        System.out.flush();
                    } else if (line.equalsIgnoreCase("P")) {
                        System.out.println("Música pulada.\n");
                        if (returnValue == 1) {
                            return 1;
                        } else {
                            return 4;
                        }
                    } else if (line.equalsIgnoreCase("R") && (currentUser.getPlan().allowsSkippingBackward())) {
                        System.out.println("Retroceder música.\n");
                        if (returnValue == 1) {
                            return 2;
                        } else {
                            return 5;
                        }
                    } else if (!line.isEmpty() && line.chars().allMatch(Character::isDigit)
                            && (currentUser.getPlan() instanceof PremiumTopPlan
                                    || currentUser.getPlan() instanceof PremiumBasePlan)) {
                        System.out.println("Tocar música com ID: " + line);
                        return Integer.parseInt(line) * 10;
                    } else if (line.isEmpty()) {
                        return 0; // Return to the menu
                    } else {
                        System.out.println("Entrada inválida. \n" + prompt);
                    }
                }
                Thread.sleep(100);
            }
        } catch (IOException | InterruptedException e) {
            return 0;
        }
        System.out.println("Música terminou.\n");
        return returnValue;
    }


    public static void updateAccount(User user) {
        while (true) {
            cleanConsole();
            System.out.println("=== Gerir Perfil ===\n");
            System.out.print(user.getProfileDetails().toString());
            System.out.println("Escolha uma das opções acima para alterar (1-6), ou 0 para finalizar.");
            String input = NewMenu.getScanner().nextLine().trim();
    
            String oldUsername = user.getUsername();
    
            try {
                Spotifum.validateInputNotEmpty(input);
                int option = Integer.parseInt(input);
    
                if (option == 0) {
                    System.out.println("Operação finalizada.\n");
                    break;
                }
    
                System.out.println("Digite o novo valor: ");
                String newValue = NewMenu.getScanner().nextLine().trim();
    
                // Chama a função do Spotifum para atualizar o perfil
                boolean success = spotifum.updateUserAccount(user, option, newValue, oldUsername);
                
                if (success) {
                    System.out.println("Alteração realizada com sucesso!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        pauseForKeyPress();
        spotifum.save(DATA_FILE);
    }


}
