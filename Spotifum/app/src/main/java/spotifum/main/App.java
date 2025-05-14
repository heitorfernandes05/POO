package spotifum.main;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Song;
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

import java.io.File;
import java.util.LinkedHashMap;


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

    private static void menuInicial() {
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

    public String getGreeting() {
        return "Spotifum\n";
    }

    // MENU DE LOGIN E REGISTO

    private static void menuLogin() {
        cleanConsole();
        System.out.println("=== Login ===");

        System.out.print("Nome de utilizador: ");
        String username = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.println("=== Login ===");
        System.out.print("Palavra-passe: ");
        String password = NewMenu.getScanner().nextLine();
        cleanConsole();

        if (username.equals("admin") && password.equals("admin")) {
            System.out.println("\nLogin bem-sucedido como administrador!");
            pauseForKeyPress();
            menuAdmin();
            return;
        } 

        User user = spotifum.getUsers().get(username);
        if (user != null && user.getPassword().equals(password)) {
            System.out.println("\nLogin bem-sucedido com o utilizador " + username + "!");
            pauseForKeyPress();

            // Verifica o tipo de subscrição do utilizador e redireciona para o menu correspondente
            SubscriptionPlan plan = user.getPlan();
            if (plan instanceof FreePlan) {
                menuUtilizadorFree(user);
            } else if (plan instanceof PremiumBasePlan) {
                menuUtilizadorPremium(user);
            } else if (plan instanceof PremiumTopPlan) {
                menuUtilizadorPremium(user);
            } else {
                System.out.println("Erro: Tipo de subscrição desconhecido. Retornando ao menu inicial.");
                pauseForKeyPress();
                menuInicial();
            }
            return;
        } else if (user != null && !(user.getPassword().equals(password))) {
            System.out.println("Erro: Palavra-passe inválida. Tente novamente.\n");
            pauseForKeyPress();
            return;
        } else {
            System.out.println("Erro: Nome de utilizador não encontrado. Tente novamente.\n");
            pauseForKeyPress();
            return;
        }
    }

    private static void menuRegister() {
        cleanConsole();
        System.out.println("=== Registar ===");
        System.out.println("Nome de utilizador: ");
        String username = NewMenu.getScanner().nextLine();
        cleanConsole();

        if (spotifum.getUsers().containsKey(username)) {
            System.out.println("Erro: O nome de utilizador '" + username + "' já existe. Por favor insira um válido\n");
            pauseForKeyPress();
            return;
        }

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
                System.out.println("Plano inválido ou não especificado. Usando plano padrão: FREE.");
                plan = new FreePlan();
                break;
        }


        User newUser = new User(username, password, username, email, address, 0, plan);
        spotifum.addUser(newUser);

        System.out.println("Utilizador '" + username + "' registado com sucesso no plano " + plan.getPlan() + "!\n");
        pauseForKeyPress();
        return;
    }

    // MENUS UTILIZADORES

    // MENU DO UTILIZADOR FREE

    private static void menuUtilizadorFree(User currentUser) {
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

    private static void menuUtilizadorPremium(User currentUser) {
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

    private static void biblioteca(User user){
        cleanConsole();
        String[] opcoesUtilizador = {
            "📀 Gerir Álbuns",
            "📝 Gerir Playlists",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Biblioteca ===");

        utilizadorMenu.setHandler(1, () -> gerirAlbuns(user));
        utilizadorMenu.setHandler(2, () -> gerirPlaylists(user));
        utilizadorMenu.setHandler(3, () -> menuUtilizadorPremium(user));

        utilizadorMenu.run();
    }

    // MENU GESTÃO DE ÁLBUNS

    private static void gerirAlbuns(User user){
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

    private static void gerirPlaylists(User user){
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


    // MENU DO ADMINISTRADOR

    private static void menuAdmin() {
        cleanConsole();
        String[] opcoesAdmin = {
            "🎵 Listar Músicas",
            "📋 Listar Playlists",
            "👤 Listar Utilizadores",
            "❌ Remover Utilizadores",
            "📀 Gerir Álbums",
            "📋 Gerir Playlists",
            "🔙 Log out"
        };

        NewMenu adminMenu = new NewMenu(opcoesAdmin, "=== Menu Admin ===");

        adminMenu.setHandler(1, App::listarMusicas);
        adminMenu.setHandler(2, () -> listarPlaylistsBiblioteca(spotifum.getUser("admin")));
        adminMenu.setHandler(3, App::listarUtilizadores);
        adminMenu.setHandler(4, App::removerUtilizadores);
        adminMenu.setHandler(5, App::menuAlbum);
        adminMenu.setHandler(6, App::menuInicial);

        adminMenu.run();
    }


    // LISTAR MÚSICAS

    private static void listarMusicas() {
        cleanConsole();
        System.out.println("=== Lista de Músicas ===");
        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.\n");
            pauseForKeyPress();
            return;
        } else {
            spotifum.getSongs().forEach((id, song) -> {
                System.out.println(song.getDescription());
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
            return;
        }
    }


    // LISTAR UTILIZADORES

    private static void listarUtilizadores() {
        cleanConsole();
        System.out.println("=== Lista de Utilizadores ===");
        if (spotifum.getUsers().isEmpty()) {
            System.out.println("Nenhum utilizador encontrado.\n");
            pauseForKeyPress();
            return;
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
            return;
        }
    }


    // REMOVER UTILIZADORES

    private static void removerUtilizadores(){
        cleanConsole();
        System.out.println("=== Remover Utilizadores ===");
        if (spotifum.getUsers().isEmpty()) {
            System.out.println("Nenhum utilizador encontrado.\n");
            pauseForKeyPress();
            return;
        } else {
            System.out.print("Digite o nome de utilizador para remover: ");
            String username = NewMenu.getScanner().nextLine();
            cleanConsole();
            if (spotifum.getUsers().containsKey(username)) {
                spotifum.removeUser(username);
                System.out.println("Utilizador removido com sucesso!\n");
                pauseForKeyPress();
            } else {
                System.out.println("Erro: Utilizador não encontrado.\n");
                pauseForKeyPress();
            }
        }
    }


    // MENU DE GESTÃO DE ÁLBUNS

    private static void menuAlbum() {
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

    private static void adicionarMusicaAlbum() {
        cleanConsole();

        int albumID = 0;
        boolean validInput = false;
        while (!validInput) {
            System.out.print("Digite o ID do álbum: ");
            if (NewMenu.getScanner().hasNextInt()) {
                albumID = NewMenu.getScanner().nextInt();
                NewMenu.getScanner().nextLine(); // Limpa o buffer de entrada
                validInput = true;
            } else {
                System.out.println("\nID inválido. Por favor, insira um número inteiro.");
                NewMenu.getScanner().nextLine(); // Limpa o buffer de entrada
            }
        }
        cleanConsole();

        Album album = spotifum.getAlbum(albumID);
        if (album == null) {
            System.out.println("Álbum não encontrado.\n");
            pauseForKeyPress();
            return;
        }

        int songID = spotifum.getSongs().size() + 1;

        System.out.print("Digite o nome da música: ");
        String songName = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.print("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine();
        cleanConsole();

        Artist newArtist = spotifum.getOrCreateArtist(artistName);

        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.print("Digite a letra da música: ");
        String lyrics = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.print("Digite a notação musical: ");
        String musicNotation = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.print("Digite o gênero da música: ");
        String stringGenre = NewMenu.getScanner().nextLine();
        cleanConsole();

        Song.Genre genre;
        try {
            genre = Song.Genre.valueOf(stringGenre.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Gênero inválido. Usando gênero padrão: POP.");
            genre = Song.Genre.POP;
        }

        System.out.print("Digite a duração da música (em segundos): ");
        int duration = Integer.parseInt(NewMenu.getScanner().nextLine());
        cleanConsole();

        Song song = new Song(songID, album.getTitle(), songName, newArtist, publisher, lyrics, musicNotation, genre, duration, 0);

        album.addSong(song);
        spotifum.addSong(song);
        System.out.println("Música adicionada ao álbum com sucesso!\n");
        pauseForKeyPress();
        return;
    }


    // CRIAR ÁLBUM

    private static void criarAlbum() {
        int albumID = spotifum.getAlbums().size() + 1;

        cleanConsole();
        System.out.print("Digite o título do álbum: ");
        String title = NewMenu.getScanner().nextLine();
        cleanConsole();

        System.out.print("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine();
        cleanConsole();

        Artist newArtist = spotifum.getOrCreateArtist(artistName);

        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine();
        cleanConsole();

        int year = 0;
        boolean validInput = false;
        while (!validInput) {
            System.out.print("Digite o ano de lançamento: ");
            if (NewMenu.getScanner().hasNextInt()) {
                year = NewMenu.getScanner().nextInt();
                NewMenu.getScanner().nextLine(); // Limpa o buffer de entrada
                validInput = true;
            } else {
                System.out.println("\nAno inválido. Por favor, insira um número inteiro.");
                NewMenu.getScanner().nextLine(); // Limpa o buffer de entrada
            }
        }
        cleanConsole();

        Album newAlbum = new Album(albumID, title, newArtist, publisher, year);
        spotifum.addAlbum(newAlbum);

        System.out.println("\nÁlbum criado com sucesso!\n");
        pauseForKeyPress();
        return;
    }


    // REMOVER ÁLBUM

    private static void removerAlbum(User user) {
        cleanConsole();

        if (user.getUsername().equals("admin")) {
            while (true) {
                System.out.print("Digite o ID do álbum para remover (ou 0 para finalizar): ");
                String input = NewMenu.getScanner().nextLine().trim();

                if (input.isEmpty()) {
                    System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                    continue; // Volta ao início do loop
                }

                try {
                    int albumID = Integer.parseInt(input);

                    if (albumID == 0) {
                        System.out.println("Operação finalizada.\n");
                        break; // Sai do loop se o usuário digitar 0
                    }

                    cleanConsole();

                    Album album = spotifum.getAlbum(albumID);
                    if (album != null) {
                        // Remove todas as músicas associadas ao álbum
                        album.getSongs().values().forEach(song -> spotifum.removeSong(song.getId()));

                        // Remove o álbum do sistema
                        spotifum.removeAlbum(albumID);
                        System.out.println("Álbum e todas as músicas associadas foram removidos com sucesso!\n");
                    } else {
                        System.out.println("Erro: Não existe um álbum com o ID " + albumID + ".\n");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
                }
            }
        } else {
            while (true) {
                System.out.print("Digite o ID do álbum para remover da sua biblioteca (ou 0 para finalizar): ");
                String input = NewMenu.getScanner().nextLine().trim();

                if (input.isEmpty()) {
                    System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                    continue; // Volta ao início do loop
                }

                try {
                    int albumID = Integer.parseInt(input);

                    if (albumID == 0) {
                        System.out.println("Operação finalizada.\n");
                        break; // Sai do loop se o usuário digitar 0
                    }

                    Album album = user.getLibrary().getAlbums().stream()
                            .filter(a -> a.getId() == albumID)
                            .findFirst()
                            .orElse(null);

                    if (album != null) {
                        user.getLibrary().removeAlbum(album);
                        System.out.println("Álbum removido da sua biblioteca com sucesso!\n");
                    } else {
                        System.out.println("Erro: Não existe um álbum com o ID " + albumID + " na sua biblioteca.\n");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
                }
            }
        }

        pauseForKeyPress();
    }
    

    // LISTAR ÁLBUNS

    private static void listarAlbunsBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Lista de Álbuns ===");
        if (user.getUsername() == "admin"){ // Listar álbuns para o menu admin
            if (spotifum.getAlbums().isEmpty()) {
                System.out.println("Nenhum álbum encontrado.\n");
                pauseForKeyPress();
                return;
            } else {
                spotifum.getAlbums().forEach((id, album) -> {
                    album.displayAllSongs();
                    System.out.println("--------------------------");
                });
                pauseForKeyPress();
                return;
            }
        } else { // Listar álbuns da biblioteca
            if (user.getLibrary().getAlbums().isEmpty()) {
                System.out.println("Nenhum álbum encontrado.\n");
                pauseForKeyPress();
                return;
            } else {
                user.getLibrary().getAlbums().forEach(( album) -> {
                    System.out.println(album.getDescription()); // Utiliza o método getDescription()
                    System.out.println("--------------------------");
                });
                pauseForKeyPress();
                return;
            }
        }
        
    }

    // ADICIONAR ÁLBUM À BIBLIOTECA

    private static void adicionarAlbumBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Álbum à Biblioteca ===");

        // Lista todos os álbuns disponíveis
        listarAlbunsBiblioteca(spotifum.getUser("admin"));

        while (true) {
            System.out.print("Digite o ID do álbum para adicionar à biblioteca (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco

            if (input.isEmpty()) {
                System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                continue; // Volta ao início do loop
            }

            try {
                int albumID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (albumID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                // cleanConsole();

                Album album = spotifum.getAlbum(albumID);
                if (album != null) {
                    // Adiciona o álbum à biblioteca do utilizador
                    user.getLibrary().addAlbum(album);
                    System.out.println("Álbum adicionado à biblioteca do utilizador '" + user.getUsername() + "' com sucesso!\n");
                } else {
                    System.out.println("Erro: Não existe um álbum com o ID " + albumID + ".\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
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


    private static void removerPlaylist(User user) {
        cleanConsole();

        while (true) {
            System.out.print("Digite o ID da playlist para remover (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco

            if (input.isEmpty()) {
                System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                continue; // Volta ao início do loop
            }

            try {
                int playlistID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                cleanConsole();

                Playlist playlist = spotifum.getPlaylist(playlistID);
                if (playlist != null) {
                    // Remove a playlist do sistema Spotifum
                    spotifum.removePlaylist(playlistID);

                    // Remove a playlist das bibliotecas dos utilizadores
                    spotifum.getUsers().values().forEach(u -> {
                        u.getLibrary().getUserPlaylists().removeIf(p -> p.getId() == playlistID);
                    });

                    System.out.println("Playlist removida com sucesso do sistema e das bibliotecas dos utilizadores!\n");
                } else {
                    System.out.println("Erro: Não existe uma playlist com o ID " + playlistID + ".\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }

        pauseForKeyPress();
    }

    private static void listarPlaylistsBiblioteca(User user) {
        cleanConsole();
        if (user.getUsername() == "admin"){ // Listar playlists para o menu admin}
            System.out.println("=== Lista de Playlists ===\n");
            if (spotifum.getPlaylists().isEmpty()) {
                System.out.println("Nenhuma playlist encontrada.\n");
                pauseForKeyPress();
                return;
            } else {
                spotifum.getPlaylists().forEach((id, playlist) -> {
                    System.out.println("- " + playlist.getName() + " (ID: " + id + ")");
                    System.out.println("  Criador: " + playlist.getUser().getUsername());
                    System.out.println("  Privacidade: " + playlist.getPrivacy());
                    System.out.println("  Número de músicas: " + playlist.getSongCount());
                    System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos");
                    System.out.println("--------------------------");
                });
                pauseForKeyPress();
                return;
            }
        } else { // Listar playlists para o menu utilizador
            System.out.println("=== Lista de Playlists ===\n");

            // Listar playlists privadas do utilizador
            System.out.println("Playlists na Biblioteca:\n");
            if (user.getLibrary().getUserPlaylists().isEmpty()) {
                System.out.println("Nenhuma playlist encontrada.");
                System.out.println("--------------------------\n");
            } else {
                user.getLibrary().getUserPlaylists().forEach(playlist -> {
                    System.out.println("- Nome: " + playlist.getName() + " (ID: " + playlist.getId() + ")");
                    System.out.println("  Criador: " + playlist.getUser().getUsername());
                    System.out.println("  Privacidade: " + playlist.getPrivacy());
                    System.out.println("  Número de músicas: " + playlist.getSongCount());
                    System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos");
                    System.out.println("--------------------------");
                });
                System.out.println("\n");
            }
        
            // Listar playlists públicas disponíveis para todos
            System.out.println("--------------------------");
            System.out.println("Playlists Públicas:\n");
            boolean publicPlaylistsFound = false;
            for (Playlist playlist : spotifum.getPlaylists().values()) {
                if (playlist instanceof UserMadePlaylist && playlist.getPrivacy() == Playlist.PlaylistPrivacy.PUBLIC) {
                    publicPlaylistsFound = true;
                    System.out.println("- Nome: " + playlist.getName() + " (ID: " + playlist.getId() + ")");
                    System.out.println("  Criador: " + playlist.getUser().getUsername());
                    System.out.println("  Número de músicas: " + playlist.getSongCount());
                    System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos");
                    System.out.println("--------------------------");
                }
            }
            if (!publicPlaylistsFound) {
                System.out.println("Nenhuma playlist pública encontrada.\n");
                System.out.println("--------------------------");
            }
            System.out.println("");
            pauseForKeyPress(); 
        }
    }

    // CRIAR E ADICIONAR PLAYLIST

    private static void criarPlaylist(User user) {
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

        // Cria a playlist
        int playlistID = spotifum.getPlaylists().size() + 1;
        UserMadePlaylist newPlaylist = new UserMadePlaylist(playlistID, playlistName, user, privacy, new LinkedHashMap<>());

        // Adiciona músicas à playlist
        System.out.println("Adicione músicas à playlist. Digite o ID da música ou 0 para finalizar:");
        while (true) {
            System.out.print("ID da música: ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco

            if (input.isEmpty()) {
                System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                continue; // Volta ao início do loop
            }

            try {
                int songID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro
                if (songID == 0) {
                    break; // Sai do loop se o usuário digitar 0
                }

                Song song = spotifum.getSong(songID);
                if (song != null) {
                    newPlaylist.addSong(song);
                    System.out.println("Música " + song.getTitle() + " adicionada à playlist!");
                } else {
                    System.out.println("Erro: Não existe uma música com o ID " + songID + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }

        // Adiciona a playlist à biblioteca do utilizador
        user.getLibrary().addUserPlaylist(newPlaylist);

        // Adiciona a playlist ao sistema de playlists
        spotifum.addPlaylist(newPlaylist);

        System.out.println("Playlist criada e adicionada à biblioteca com sucesso!");
        pauseForKeyPress();
    }

    // ADICIONAR PLAYLIST

    private static void adicionarPlaylistBiblioteca(User user) {
        cleanConsole();
        System.out.println("=== Adicionar Playlist à Biblioteca ===");

        while (true) {
            System.out.print("Digite o ID da playlist para adicionar à biblioteca (ou 0 para finalizar): ");
            String input = NewMenu.getScanner().nextLine().trim(); // Lê a entrada e remove espaços em branco

            if (input.isEmpty()) {
                System.out.println("Erro: Entrada vazia. Por favor, insira um número válido ou 0 para finalizar.");
                continue; // Volta ao início do loop
            }

            try {
                int playlistID = Integer.parseInt(input); // Tenta converter a entrada para um número inteiro

                if (playlistID == 0) {
                    System.out.println("Operação finalizada.\n");
                    break; // Sai do loop se o usuário digitar 0
                }

                cleanConsole();

                Playlist playlist = spotifum.getPlaylist(playlistID);
                if (playlist != null) {
                    // Verifica se a playlist é do tipo UserMadePlaylist
                    if (playlist instanceof UserMadePlaylist) {
                        UserMadePlaylist userMadePlaylist = (UserMadePlaylist) playlist;

                        // Verifica se a playlist é pública
                        if (userMadePlaylist.getPrivacy() == Playlist.PlaylistPrivacy.PUBLIC) {
                            user.getLibrary().addUserPlaylist(userMadePlaylist);
                            System.out.println("Playlist pública adicionada à biblioteca com sucesso!\n");
                        } else {
                            System.out.println("Erro: Apenas playlists públicas podem ser adicionadas à biblioteca.\n");
                        }
                    } else {
                        System.out.println("Erro: Apenas playlists do tipo 'UserMadePlaylist' podem ser adicionadas à biblioteca.\n");
                    }
                } else {
                    System.out.println("Erro: Não existe uma playlist com o ID " + playlistID + ".\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Entrada inválida. Por favor, insira um número válido ou 0 para finalizar.");
            }
        }

        pauseForKeyPress();
    }

    // FUNCIONALIDADADES

    private static void tocarMusicaAleatoria(User currentUser) {
        cleanConsole();
        System.out.println("=== Tocar Música Aleatória ===");

        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.\n");
            pauseForKeyPress();
            return;
        }

        // Seleciona uma música aleatória
        int randomIndex = (int) (Math.random() * spotifum.getSongs().size());
        Song randomSong = (Song) spotifum.getSongs().values().toArray()[randomIndex];

        // Toca a música para o utilizador atual
        randomSong.play(currentUser);
        pauseForKeyPress();
    }


    // Povoar a base de dados inicial

    private static void initializeData() {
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

    private static void cleanConsole() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("Não foi possível limpar o console.");
        }
    }

    private static void pauseForKeyPress() {
        System.out.println("Pressione Enter para continuar.");
        try {
            System.in.read(); // Aguarda o usuário pressionar Enter
        } catch (Exception e) {
            System.out.println("Erro ao aguardar entrada do usuário.");
        }
    }
}
