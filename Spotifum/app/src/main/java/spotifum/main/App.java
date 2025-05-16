package spotifum.main;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Song;
import spotifum.model.Statistics;
import spotifum.model.SubscriptionPlan;
import spotifum.model.User;
import spotifum.service.Spotifum;
import spotifum.service.UploadData;
import spotifum.model.FreePlan;
import spotifum.model.PremiumBasePlan;
import spotifum.model.PremiumTopPlan;
import spotifum.model.Library;
import spotifum.model.Playlist;
import spotifum.model.UserMadePlaylist;
import spotifum.model.AutomaticallyGeneratedPlaylist;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


public class App {
    private static final String DATA_FILE = "spotifum_data.ser"; 
    private static Spotifum spotifum; 

    public static void main(String[] args) {

        
        // Carregar os dados ao iniciar
        spotifum = Spotifum.load(DATA_FILE);
        
        String jsonFilePath = App.class.getClassLoader().getResource("Data.json").getPath();
        File file = new File(jsonFilePath);
        if (!file.exists()) {
            System.err.println("JSON file not found at: " + jsonFilePath);
            return;
        }
        UploadData.loadDataFromJson(jsonFilePath, spotifum);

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
    
        System.out.print("Nome de utilizador: ");
        String username = NewMenu.getScanner().nextLine();
        cleanConsole();
    
        System.out.println("=== Login ===");
        System.out.print("Palavra-passe: ");
        String password = NewMenu.getScanner().nextLine();
        cleanConsole();
    
        // Chama a função realizarLogin
        spotifum.realizarLogin(username, password);
    }

    public static void menuRegister() {
        cleanConsole();
        System.out.println("=== Registar ===");
        System.out.println("Nome de utilizador: ");
        String username = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Palavra-passe: ");
        String password = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Email: ");
        String email = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.println("=== Registar ===");
        System.out.println("Endereço: ");
        String address = NewMenu.getScanner().nextLine();   
        cleanConsole(); 

        System.out.println("=== Registar ===");
        System.out.println("Plano de subscrição (FREE, PREMIUM_BASE ou PREMIUM_TOP): ");
        String planString = NewMenu.getScanner().nextLine();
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

    public static void menuUtilizadorFree(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "🎼 Tocar Música Aleatória",
            "🔙 Log out"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador FREE ===");

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, () -> tocarMusicaAleatoria(currentUser)); // Passa o utilizador atual
        utilizadorMenu.setHandler(3, App::menuInicial);

        utilizadorMenu.run();
    }

    // MENU DO UTILIZADOR PREMIUM

    public static void menuUtilizadorPremium(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📜 Listar Álbuns existentes",
            "📚 Aceder Biblioteca",
            "🔙 Log out"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador PREMIUM===");

        User admin = spotifum.getUser("admin");

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, () -> listarAlbunsBiblioteca(admin));
        utilizadorMenu.setHandler(3, () -> biblioteca(currentUser));
        utilizadorMenu.setHandler(4, App::menuInicial);

        utilizadorMenu.run();
    }

    // MENU DA BIBLIOTECA BASE

    public static void biblioteca(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "📀 Gerir Álbuns",
            "📝 Gerir Playlists",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Biblioteca ===");


        utilizadorMenu.setHandler(1, () -> gerirAlbuns(user));
        if (user.getPlan() instanceof PremiumBasePlan){
            utilizadorMenu.setHandler(2, () -> gerirPlaylistsBase(user));
        } else {
            utilizadorMenu.setHandler(2, () -> gerirPlaylistsTop(user));
        }
        utilizadorMenu.setHandler(3, () -> menuUtilizadorPremium(user));

        utilizadorMenu.run();
    }

    // MENU GESTÃO DE ÁLBUNS

    public static void gerirAlbuns(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "➕ Adicionar Álbum",
            "❌ Remover Álbum",
            "📜 Listar Álbuns da biblioteca",
            "📝 Criar e adicionar Playlist",
            "➕ Adicionar Playlist pública à biblioteca",
            "❌ Remover Playlist",
            "📋 Listar Playlists da biblioteca",
            "🔙 Log out"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão dos Álbuns ===");

        utilizadorMenu.setHandler(1, () -> adicionarAlbumBiblioteca(user));
        utilizadorMenu.setHandler(2, () -> removerAlbum(user));
        utilizadorMenu.setHandler(3, () -> listarAlbunsBiblioteca(user));
        utilizadorMenu.setHandler(4, () -> biblioteca(user));

        utilizadorMenu.run();
    }

    // MENU DE GESTÃO DAS PLAYLISTS PREMIUM_BASE

    public static void gerirPlaylistsBase(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "📝 Criar e adicionar Playlist",
            "➕ Adicionar Playlist pública à biblioteca",
            "❌ Remover Playlist",
            "📋 Listar Playlists da biblioteca",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists PREMIUM_BASE ===");

        utilizadorMenu.setHandler(1, () -> criarPlaylist(user));
        utilizadorMenu.setHandler(2, () -> adicionarPlaylistBiblioteca(user));
        utilizadorMenu.setHandler(3, () -> removerPlaylist(user));
        utilizadorMenu.setHandler(4, () -> listarPlaylistsBiblioteca(user));
        utilizadorMenu.setHandler(5, () -> biblioteca(user));

        utilizadorMenu.run();
    }


    // MENU DE GESTÃO DAS PLAYLISTS PREMIUM_TOP
    public static void gerirPlaylistsTop(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "📝 Playlists criadas por ti",
            "   Playlists geradas automaticamente",
            "➕ Adicionar Playlist pública à biblioteca",
            "📋 Listar Playlists da biblioteca", 
            "❌ Remover Playlist",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists PREMIUM_TOP ===");

        utilizadorMenu.setHandler(1, () -> gerirUserMade(user));
        utilizadorMenu.setHandler(2, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(3, () -> adicionarPlaylistBiblioteca(user));
        utilizadorMenu.setHandler(4, () -> listarPlaylistsBiblioteca(user));
        utilizadorMenu.setHandler(5, () -> removerPlaylist(user));
        utilizadorMenu.setHandler(6, () -> biblioteca(user));

        utilizadorMenu.run();
    }


    // MENU DE GESTÃO DAS PLAYLISTS CRIADAS PELO UTILIZADOR

    public static void gerirUserMade(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "➕ Adicionar Música à Playlist",
            "❌ Remover Música da Playlist",
            "📜 Listar Playlists criadas por ti",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists criadas por ti ===");

        utilizadorMenu.setHandler(1, () -> adicionarMusicaPlaylist(user));
        utilizadorMenu.setHandler(2, () -> removerMusicaPlaylist(user));
        utilizadorMenu.setHandler(3, () -> listarPlaylistsBiblioteca(user));
        utilizadorMenu.setHandler(4, () -> gerirPlaylistsTop(user));

        utilizadorMenu.run();
    }

    // ADICIONAR MÚSICA À PLAYLIST

    public static void adicionarMusicaPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Música à Playlist ===");
    
        int playlistID;
        while (true) {
            System.out.print("Digite o ID da Playlist (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input);
                playlistID = Integer.parseInt(input);
                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    return;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }
    
        int songID;
        while (true) {
            System.out.print("Digite o ID da Música (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input);
                songID = Integer.parseInt(input);
                if (songID == 0) {
                    System.out.println("Operação finalizada.\n");
                    return;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }
    
        try {
            // Chama a função de Spotifum para adicionar a música à playlist
            spotifum.addSongToPlaylist(user, playlistID, songID);
            System.out.println("Música adicionada à Playlist com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
    }


    // REMOVER MÚSICA DA PLAYLIST

    public static void removerMusicaPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Remover Música da Playlist ===");
    
        int playlistID;
        while (true) {
            System.out.print("Digite o ID da Playlist (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                playlistID = Integer.parseInt(input);
                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    return;
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        int songID;
        while (true) {
            System.out.print("Digite o ID da Música para remover (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                songID = Integer.parseInt(input);
                if (songID == 0) {
                    System.out.println("Operação finalizada.\n");
                    return;
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        try {
            // Chama a função de Spotifum para remover a música da playlist
            spotifum.removeSongFromPlaylist(user, playlistID, songID);
            System.out.println("Música removida da Playlist com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
    }


    // MENU DE GESTÃO DAS PLAYLISTS GERADAS AUTOMATICAMENTE

    public static void gerirAutomatically(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "➕ Gerar Playlist de Músicas Favoritas",
            "❌ Gerar Playlist de Músicas Favoritas com um determinado tempo total",
            "❌ Gerar Playlist de um determinado género com um determinado tempo total",
            "❌ Gerar Playlist de Músicas Explícitas Favoritas",
            "📜 Listar Playlists geradas automaticamente",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Gestão das Playlists geradas automaticamente ===");

        utilizadorMenu.setHandler(1, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(2, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(3, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(4, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(5, () -> gerirAutomatically(user));
        utilizadorMenu.setHandler(6, () -> gerirPlaylistsTop(user));

        utilizadorMenu.run();
    }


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

        adminMenu.setHandler(1, App::listarMusicas);
        adminMenu.setHandler(2, () -> listarPlaylistsBiblioteca(spotifum.getUser("admin")));
        adminMenu.setHandler(3, App::listarUtilizadores);
        adminMenu.setHandler(4, App::removerUtilizadores);
        adminMenu.setHandler(5, App::menuAlbum);
        adminMenu.setHandler(6, App::menuEstatisticas);
        adminMenu.setHandler(7, App::menuInicial);

        adminMenu.run();
    }


    // LISTAR MÚSICAS

    public static void listarMusicas() {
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

    public static void listarUtilizadores() {
        cleanConsole();
        System.out.println("=== Lista de Utilizadores ===");
        if (spotifum.getUsers().isEmpty()) {
            System.out.println("Nenhum utilizador encontrado.\n");
            pauseForKeyPress();
        } else {
            spotifum.getUsers().forEach((username, user) -> {
                System.out.println("Nome de utilizador: " + username);
                System.out.println("Nome: " + user.getName());
                System.out.println("Email: " + user.getEmail());
                System.out.println("Endereço: " + user.getAddress());
                System.out.println("Plano: " + user.getPlan().getPlan());
                System.out.println("Pontos: " + user.getPoints());
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
        }
    }


    // REMOVER UTILIZADORES

    public static void removerUtilizadores() {
        cleanConsole();
        System.out.println("=== Remover Utilizadores ===");
    
        if (spotifum.getUsers().isEmpty()) {
            System.out.println("Nenhum utilizador encontrado.\n");
            pauseForKeyPress();
            return;
        }
    
        System.out.print("Digite o nome de utilizador para remover: ");
        String username = NewMenu.getScanner().nextLine().trim();
    
        try {
            // Chama a função de Spotifum para remover o utilizador
            spotifum.removeUserByUsername(username);
            System.out.println("Utilizador removido com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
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

        albumMenu.setHandler(1, App::adicionarMusicaAlbum);
        albumMenu.setHandler(2, App::criarAlbum);
        albumMenu.setHandler(3, () -> removerAlbum(admin));
        albumMenu.setHandler(4, () -> listarAlbunsBiblioteca(admin));
        albumMenu.setHandler(5, App::menuAdmin);

        albumMenu.run();
    }


    // ADICIONAR MÚSICA A ÁLBUM

    public static void adicionarMusicaAlbum() {
        cleanConsole();
        System.out.println("=== Adicionar Música a Álbum ===");
    
        int albumID = 0;
        while (true) {
            System.out.print("Digite o ID do álbum: ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                albumID = Integer.parseInt(input);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        System.out.print("Digite o nome da música: ");
        String songName = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite a letra da música: ");
        String lyrics = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite a notação musical: ");
        String musicNotation = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite o género da música: ");
        String genreString = NewMenu.getScanner().nextLine().trim();
    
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
            spotifum.addSongToAlbum(albumID, songName, artistName, publisher, lyrics, musicNotation, genreString, duration);
            System.out.println("Música adicionada ao álbum com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
    }


    // CRIAR ÁLBUM

    public static void criarAlbum() {
        cleanConsole();
        System.out.println("=== Criar Álbum ===");
    
        System.out.print("Digite o título do álbum: ");
        String title = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine().trim();
    
        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine().trim();
    
        int year = 0;
        while (true) {
            System.out.print("Digite o ano de lançamento: ");
            String input = NewMenu.getScanner().nextLine().trim();
    
            try {
                Spotifum.validateInputNotEmpty(input); // Valida se a entrada não está vazia
                year = Integer.parseInt(input);
                if (year <= 0) {
                    throw new IllegalArgumentException("Erro: Ano de lançamento inválido. Por favor, insira um ano válido.");
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        try {
            // Chama a função de Spotifum para criar o álbum
            spotifum.createAlbum(title, artistName, publisher, year);
            System.out.println("\nÁlbum criado com sucesso!\n");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    
        pauseForKeyPress();
    }


    // REMOVER ÁLBUM

    public static void removerAlbum(User user) {
        cleanConsole();
        System.out.println("=== Remover Álbum ===");
    
        while (true) {
            System.out.print("Digite o ID do álbum para remover (ou 0 para finalizar): ");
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
    

    // LISTAR ÁLBUNS

    public static void listarAlbunsBiblioteca(User user) {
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

    public static void adicionarAlbumBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Álbum à Biblioteca ===");

        while (true) {
            System.out.print("Digite o ID do álbum para adicionar à biblioteca (ou 0 para finalizar): ");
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
                System.out.println("Álbum adicionado à biblioteca do utilizador '" + user.getUsername() + "' com sucesso!\n");
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        pauseForKeyPress();
    }

    // MENU DE GESTÃO DE PLAYLISTS

    public static void menuPlaylistAdmin() {
        cleanConsole();
        String[] opcoesPlaylist = {
            "❌ Remover Playlist",
            "📜 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu playlistMenu = new NewMenu(opcoesPlaylist, "=== Menu Playlist ===");

        User admin = spotifum.getUser("admin");

        playlistMenu.setHandler(1, () -> removerPlaylist (admin));
        playlistMenu.setHandler(2, () -> listarPlaylistsBiblioteca(admin));
        playlistMenu.setHandler(3, App::menuAdmin);

        playlistMenu.run();
    }


    // REMOVER PLAYLIST
    public static void removerPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Remover Playlist ===");
    
        while (true) {
            System.out.print("Digite o ID da playlist para remover (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco
    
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
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        pauseForKeyPress();
    }


    // LISTAR AS PLAYLISTS DAS BIBLIOTECAS

    public static void listarPlaylistsBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Lista de Playlists ===\n");
    
        // Obtém as playlists relevantes para o usuário
        List<Playlist> playlists = spotifum.getPlaylistsForUser(user);
    
        if (playlists.isEmpty()) {
            System.out.println("Nenhuma playlist encontrada.\n");
        } else {
            playlists.forEach(playlist -> {
                System.out.println("- Nome: " + playlist.getName() + " (ID: " + playlist.getId() + ")");
                System.out.println("  Criador: " + playlist.getUser().getUsername());
                System.out.println("  Privacidade: " + playlist.getPrivacy());
                System.out.println("  Número de músicas: " + playlist.getSongCount());
                System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos");
                System.out.println("--------------------------");
            });
        }
    
        pauseForKeyPress();
    }

    
    // CRIAR E ADICIONAR PLAYLIST

    public static void criarPlaylist(User user) {
        cleanConsole();
        System.out.println("=== Criar Playlist ===");

        // Solicita o nome da playlist
        System.out.print("Digite o nome da playlist: ");
        String playlistName = NewMenu.getScanner().nextLine();
        cleanConsole();

        Playlist.PlaylistPrivacy privacy;

        // Verifica o plano do utilizador
        if (user.getPlan() instanceof PremiumTopPlan) {
            // Permite escolher entre pública e privada
            System.out.println("Escolha a privacidade da playlist:");
            System.out.println("1 - Pública");
            System.out.println("2 - Privada");
            int privacyOption = Integer.parseInt(NewMenu.getScanner().nextLine());
            cleanConsole();

            if (privacyOption == 1) {
                privacy = Playlist.PlaylistPrivacy.PUBLIC;
            } else if (privacyOption == 2) {
                privacy = Playlist.PlaylistPrivacy.PRIVATE;
            } else {
                System.out.println("Opção inválida. Definindo como privada por padrão.");
                privacy = Playlist.PlaylistPrivacy.PRIVATE;
            }
        } else {
            // Define automaticamente como privada
            System.out.println("Utilizadores com plano PREMIUM_BASE só podem criar playlists privadas.\n");
            privacy = Playlist.PlaylistPrivacy.PRIVATE;
        }

        // Coleta os IDs das músicas
        List<Integer> songIDs = new ArrayList<>();
        System.out.println("Adicione músicas à playlist. Digite o ID da música ou 0 para finalizar:");
        while (true) {
            System.out.print("ID da música: ");
            String input = NewMenu.getScanner().nextLine().trim();

            try {
                Spotifum.validateInputNotEmpty(input);
                int songID = Integer.parseInt(input);
                if (songID == 0) {
                    break;
                }
                songIDs.add(songID);
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }

        // Chama a função de Spotifum para criar a playlist
        try {
            spotifum.createPlaylist(user, playlistName, privacy, songIDs);
            System.out.println("Playlist criada e adicionada à biblioteca com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        pauseForKeyPress();
    }

    // ADICIONAR PLAYLIST

    public static void adicionarPlaylistBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Playlist à Biblioteca ===");
    
        while (true) {
            System.out.print("Digite o ID da playlist para adicionar à biblioteca (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco
    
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
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    
        pauseForKeyPress();
    }

    // ESTATÍSTICAS

    public static void menuEstatisticas() {
        cleanConsole();
        String[] opcoesEstatisticas = {
            "1️⃣ Música mais reproduzida",
            "2️⃣ Intérprete mais escutado",
            "3️⃣ Utilizador que mais músicas ouviu",
            "4️⃣ Utilizador com mais pontos",
            "5️⃣ Tipo de música mais reproduzida",
            "6️⃣ Quantidade de playlists públicas",
            "7️⃣ Utilizador com mais playlists",
            "🔙 Voltar"
        };

        NewMenu estatisticasMenu = new NewMenu(opcoesEstatisticas, "=== Estatísticas ===");

        estatisticasMenu.setHandler(1, () -> {
            Song song = Statistics.query1(new ArrayList<>(spotifum.getSongs().values()));
            System.out.println("Música mais reproduzida: " + (song != null ? song.getTitle() : "Nenhuma música encontrada."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(2, () -> {
            Artist artist = Statistics.query2(new ArrayList<>(spotifum.getSongs().values()));
            System.out.println("Intérprete mais escutado: " + (artist != null ? artist.getName() : "Nenhum intérprete encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(3, () -> {
            User user = Statistics.query3(new ArrayList<>(spotifum.getUsers().values()), null, null);
            System.out.println("Utilizador que mais músicas ouviu: " + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(4, () -> {
            User user = Statistics.query4(new ArrayList<>(spotifum.getUsers().values()));
            System.out.println("Utilizador com mais pontos: " + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(5, () -> {
            String genre = Statistics.query5(new ArrayList<>(spotifum.getSongs().values()));
            System.out.println("Tipo de música mais reproduzida: " + (genre != null ? genre : "Nenhum tipo encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(6, () -> {
            long count = Statistics.query6(new ArrayList<>(spotifum.getPlaylists().values()));
            System.out.println("Quantidade de playlists públicas: " + count);
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(7, () -> {
            User user = Statistics.query7(spotifum);
            System.out.println("Utilizador com mais playlists: " + (user != null ? user.getUsername() : "Nenhum utilizador encontrado."));
            pauseForKeyPress();
        });

        estatisticasMenu.setHandler(8, App::menuAdmin);

        estatisticasMenu.run();
    }

    // FUNCIONALIDADADES

    public static void tocarMusicaAleatoria(User currentUser) {
        
        try {
            while (true) {
                cleanConsole();
                System.out.println("=== A Tocar Músicas Em Shuffle ===");
                Song randomSong = spotifum.playRandomSong();
                List<String> playOutput = randomSong.play(currentUser);
                playOutput.forEach(System.out::println);

                if (!musicInputController(randomSong)) {
                    break;
                }
            }
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
    


    // Povoar a base de dados inicial

    public static void initializeData() {
        // Criação do utilizador admin
        User admin = new User("admin", "admin", "Admin", "admin@gmail.com", "Admin Street", 0, new PremiumBasePlan());
        spotifum.addUser(admin);

        User quim = new User("quim", "123", "Quim", "quim@gmail.com", "Bouça do Cabo", 0, new PremiumBasePlan());;
        User henrique = new User("henrique", "123", "Henrique", "hbrito@gmail.com", "Casa do Caralho", 0, new PremiumTopPlan());
        spotifum.addUser(quim);
        spotifum.addUser(henrique);

        // Criação do artista
        Artist artist = spotifum.getOrCreateArtist("Luan Santana");
    
        // Criação do álbum
        int albumID = spotifum.getAlbums().size() + 1;
        Album album = new Album(albumID, "Luan City", artist, "Luan Publisher", 2023);
    
        // Criação de playlists
        UserMadePlaylist playlist1 = new UserMadePlaylist(1, "Favoritas do Quim", quim, Playlist.PlaylistPrivacy.PRIVATE, new LinkedHashMap<>());
        UserMadePlaylist playlist2 = new UserMadePlaylist (2, "Favoritas do Henrique", henrique, Playlist.PlaylistPrivacy.PUBLIC, new LinkedHashMap<>());
        UserMadePlaylist playlist3 = new UserMadePlaylist (3, "Luan Santana Brabo", henrique, Playlist.PlaylistPrivacy.PUBLIC, new LinkedHashMap<>());


        // Criação das músicas
        Song song1 = new Song(1, album.getTitle(), "Meio Termo", artist, "Luan Publisher", "Ohhh vida.", "DÓ RÉ MI", Song.Genre.POP, 180, 0);
        Song song2 = new Song(2, album.getTitle(), "Vingança", artist, "Luan Publisher", "Euuu vou pegar todo mundo.", "RÉ RÉ RÉ", Song.Genre.POP, 200, 0);
        Song song3 = new Song(3, album.getTitle(), "Incondicional", artist, "Luan Publisher", "É incondicional, você tem a forma exata pra me prender.", "MI MI MI", Song.Genre.POP, 240, 0);
    
        // Adiciona as músicas ao álbum
        album.addSong(song1);
        album.addSong(song2);
        album.addSong(song3);
    
        // Adicionar músicas a playlist
        playlist1.addSong(song1);
        playlist1.addSong(song2);
        
        playlist2.addSong(song3);

        playlist3.addSong(song1);
        playlist3.addSong(song2);
        playlist3.addSong(song3);

        // Adiciona o álbum e as músicas ao sistema
        spotifum.addAlbum(album);
        spotifum.addSong(song1);
        spotifum.addSong(song2);
        spotifum.addSong(song3);

        // Adiciona as playlists ao sistema
        spotifum.addPlaylist(playlist1);
        spotifum.addPlaylist(playlist2);
        spotifum.addPlaylist(playlist3);

        // Adiciona as playlists às bibliotecas
        quim.getLibrary().addUserPlaylist(playlist1);
        henrique.getLibrary().addUserPlaylist(playlist2);
        henrique.getLibrary().addUserPlaylist(playlist3);
    
        System.out.println("Dados iniciais carregados com sucesso!");
    }

    // Clean console method

    public static void cleanConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (IOException e) {
            System.out.println("Não foi possível limpar a consola.");
        } catch (InterruptedException e) {
            System.out.println("Não foi possível limpar a consola.");
        }
    }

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

    public static boolean musicInputController(Song song) {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String prompt = 
            "Pressione 'P' + Enter para pular a música.\n" +
            "Pressione Enter para voltar ao menu.";
        System.out.println(prompt);

        long songDurationMillis = song.getDurationSeconds() * 1000L; // Convert duration to milliseconds
        long startTime = System.currentTimeMillis();

        try {
            while (System.currentTimeMillis() - startTime < songDurationMillis) {
                if (br.ready()) {
                    String line = br.readLine();
                    if (line == null) {
                        return true; // Continue playing next song
                    }
                    line = line.trim();
                    if (line.equalsIgnoreCase("P")) {
                        System.out.println("Música pulada.\n");
                        return true; // Skip to the next song
                    }
                    if (line.isEmpty()) {
                        return false; // Return to the menu
                    }
                    System.out.println("Entrada inválida. " + prompt);
                }
                Thread.sleep(100); // Small delay to prevent busy-waiting
            }
        } catch (IOException | InterruptedException e) {
            return true; // Continue playing next song in case of error
        }
        System.out.println("Música terminou.\n");
        return true; // Continue playing next song after the duration ends
    }

}
