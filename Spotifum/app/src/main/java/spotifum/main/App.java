package spotifum.main;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Song;
import spotifum.model.SubscriptionPlan;
import spotifum.model.User;
import spotifum.service.Spotifum;
import spotifum.model.FreePlan;
import spotifum.model.PremiumBasePlan;
import spotifum.model.PremiumTopPlan;


public class App {
    private static Spotifum spotifum = new Spotifum(); // Instância central do serviço Spotifum

    public static void main(String[] args) {
        cleanConsole();
        initializeData();
        menuInicial();
    }

    private static void menuInicial() {
        while (true) {
            cleanConsole();
            String[] opcoes = {
                "👤 Login",
                "🔒 Registar"
            };

            NewMenu menu = new NewMenu(opcoes, "=== Menu Inicial ===");

            menu.setHandler(1, App::menuLogin);
            menu.setHandler(2, App::menuRegister);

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
                menuUtilizadorPremiumBase(user);
            } else if (plan instanceof PremiumTopPlan) {
                menuUtilizadorPremiumTop(user);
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

    // MENU DO UTILIZADOR FREE

    private static void menuUtilizadorFree(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📀 Listar Álbums",
            "📋 Listar Playlists",
            "🎼 Tocar Música Aleatória",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador FREE ===");

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, App::listarAlbuns);
        utilizadorMenu.setHandler(3, App::listarPlaylists);
        utilizadorMenu.setHandler(4, () -> tocarMusicaAleatoria(currentUser)); // Passa o utilizador atual
        utilizadorMenu.setHandler(5, App::menuInicial);

        utilizadorMenu.run();
    }

    // MENUS UTILIZADORES

    // MENU DO UTILIZADOR PREMIUM BASE

    private static void menuUtilizadorPremiumBase(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📀 Listar Álbums",
            "📋 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador PREMIUM BASE ===");

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, App::listarAlbuns);
        utilizadorMenu.setHandler(3, App::listarPlaylists);
        utilizadorMenu.setHandler(5, App::menuInicial);

        utilizadorMenu.run();
    }

    // MENU DO UTILIZADOR PREMIUM TOP

    private static void menuUtilizadorPremiumTop(User currentUser) {
        cleanConsole();
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📀 Listar Álbums",
            "📋 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador, "=== Menu Utilizador PREMIUM TOP ===");

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, App::listarAlbuns);
        utilizadorMenu.setHandler(3, App::listarPlaylists);
        utilizadorMenu.setHandler(4, App::menuInicial);

        utilizadorMenu.run();
    }


    // MENU DO ADMINISTRADOR

    private static void menuAdmin() {
        cleanConsole();
        String[] opcoesAdmin = {
            "🎵 Listar Músicas",
            "👤 Listar Utilizadores",
            "📀 Gerir Álbums",
            "📋 Gerir Playlists",
            "🔙 Voltar"
        };

        NewMenu adminMenu = new NewMenu(opcoesAdmin, "=== Menu Admin ===");

        adminMenu.setHandler(1, App::listarMusicas);
        adminMenu.setHandler(2, App::listarUtilizadores);
        adminMenu.setHandler(3, App::menuAlbum);
        adminMenu.setHandler(4, App::menuPlaylist);
        adminMenu.setHandler(5, App::menuInicial);

        adminMenu.run();
    }

    private static void listarMusicas() {
        cleanConsole();
        System.out.println("=== Lista de Músicas ===");
        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.\n");
            pauseForKeyPress();
            return;
        } else {
            spotifum.getSongs().forEach((id, song) -> {
                System.out.println("ID: " + id);
                System.out.println("Título: " + song.getTitle());
                System.out.println("Artista: " + song.getArtist().getName());
                System.out.println("Gênero: " + song.getGenre());
                System.out.println("Duração: " + song.getDuration());
                System.out.println("Número de reproduções: " + song.getPlayCount());
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
            return;
        }
    }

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

        albumMenu.setHandler(1, App::adicionarMusicaAlbum);
        albumMenu.setHandler(2, App::criarAlbum);
        albumMenu.setHandler(3, App::removerAlbum);
        albumMenu.setHandler(4, App::listarAlbuns);
        albumMenu.setHandler(5, App::menuAdmin);

        albumMenu.run();
    }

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

    private static void removerAlbum() {
        cleanConsole();
        System.out.print("Digite o ID do álbum para remover: ");
        int albumID = Integer.parseInt(NewMenu.getScanner().nextLine());
        cleanConsole();

        if (spotifum.getAlbum(albumID) != null) {
            spotifum.removeAlbum(albumID);
            System.out.println("Álbum removido com sucesso!\n");
            pauseForKeyPress();
            return;
        } else {
            System.out.println("Erro: Não existe um álbum com o ID " + albumID + ".\n");
            pauseForKeyPress();
            return;
        }
    }
    
    private static void listarAlbuns() {
        cleanConsole();
        System.out.println("=== Lista de Álbuns ===");
        if (spotifum.getAlbums().isEmpty()) {
            System.out.println("Nenhum álbum encontrado.\n");
            pauseForKeyPress();
            return;
        } else {
            spotifum.getAlbums().forEach((id, album) -> {
                System.out.println("- " + album.getTitle() + " (ID: " + id + ")");
                System.out.println("  Artista: " + album.getArtist().getName());
                System.out.println("  Editora: " + album.getPublisher());
                System.out.println("  Ano: " + album.getYear());
                System.out.println("  Número de músicas: " + album.getSongCount());
                System.out.println("  Duração total: " + album.getTotalDuration() + " segundos\n");
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
            return;
        }
    }

    // MENU DE GESTÃO DE PLAYLISTS

    public static void menuPlaylist() {
        cleanConsole();
        String[] opcoesPlaylist = {
            "❌ Remover Playlist",
            "📜 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu playlistMenu = new NewMenu(opcoesPlaylist, "=== Menu Playlist ===");

        playlistMenu.setHandler(1, App::removerPlaylist);
        playlistMenu.setHandler(2, App::listarPlaylists);
        playlistMenu.setHandler(3, App::menuAdmin);

        playlistMenu.run();
    }


    private static void removerPlaylist() {
        cleanConsole();
        System.out.print("Digite o ID da playlist para remover: ");
        int playlistID = Integer.parseInt(NewMenu.getScanner().nextLine());
        cleanConsole();

        if (spotifum.getPlaylist(playlistID) != null) {
            spotifum.removePlaylist(playlistID);
            System.out.println("Playlist removida com sucesso!\n");
            pauseForKeyPress();
            return;
        } else {
            System.out.println("Erro: Não existe uma playlist com o ID " + playlistID + ".\n");
            pauseForKeyPress();
            return;
        }
    }

    private static void listarPlaylists() {
        cleanConsole();
        System.out.println("=== Lista de Playlists ===");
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
                System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos\n");
                System.out.println("--------------------------");
            });
            pauseForKeyPress();
            return;
        }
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
        System.out.println("Tocando: " + randomSong.getTitle() + " de " + randomSong.getArtist().getName());
        randomSong.play(currentUser);
        pauseForKeyPress();
    }


    // Povoar a base de dados inicial

    private static void initializeData() {
        // Criação do artista
        Artist artist = spotifum.getOrCreateArtist("Luan Santana");
    
        // Criação do álbum
        int albumID = spotifum.getAlbums().size() + 1;
        Album album = new Album(albumID, "Luan City", artist, "Luan Publisher", 2023);
    
        // Criação das músicas
        Song song1 = new Song(1, album.getTitle(), "Meio Termo", artist, "Luan Publisher", "Ohhh vida.", "DÓ RÉ MI", Song.Genre.POP, 180, 0);
        Song song2 = new Song(2, album.getTitle(), "Vingança", artist, "Luan Publisher", "Euuu vou pegar todo mundo.", "RÉ RÉ RÉ", Song.Genre.POP, 200, 0);
        Song song3 = new Song(3, album.getTitle(), "Incondicional", artist, "Luan Publisher", "É incondicional, você tem a forma exata pra me prender.", "MI MI MI", Song.Genre.POP, 240, 0);
    
        // Adiciona as músicas ao álbum
        album.addSong(song1);
        album.addSong(song2);
        album.addSong(song3);
    
        // Adiciona o álbum e as músicas ao sistema
        spotifum.addAlbum(album);
        spotifum.addSong(song1);
        spotifum.addSong(song2);
        spotifum.addSong(song3);
    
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
