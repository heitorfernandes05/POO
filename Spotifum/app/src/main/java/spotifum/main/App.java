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
    private static final String DATA_FILE = "spotifum_data.ser"; // Caminho do arquivo de persistência
    private static Spotifum spotifum; // Instância central do serviço Spotifum

    public static void main(String[] args) {
        // Carregar os dados ao iniciar
        spotifum = Spotifum.load(DATA_FILE);
        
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

        NewMenu menu = new NewMenu(opcoes);

        menu.setHandler(1, App::menuLogin);
        menu.setHandler(2, App::menuRegister);

        // Adicionar lógica para salvar os dados ao sair
        menu.setHandler(3, () -> {
            System.out.println("Saindo do programa...");
            spotifum.save(DATA_FILE); // Salvar os dados antes de sair
            System.exit(0); // Encerrar o programa
        });

        menu.run();
    }
}

    public String getGreeting() {
        return "Spotifum\n";
    }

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
        System.out.println("\nLogin bem-sucedido com o utilizador" + username + "!");
        pauseForKeyPress();
        menuUtilizador();
        return;
        } else if ( user != null && !(user.getPassword().equals(password))){
            System.out.println("Erro: Palavra-passe inválida. Tente novamente.\n");
            pauseForKeyPress();
            menuInicial();
            return;
        } else {
            System.out.println("Erro: Nome de utilizador não encontrado. Tente novamente.\n");
            pauseForKeyPress();
            menuInicial();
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
            menuInicial();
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
        menuUtilizador();
    }

    private static void menuAdmin() {
        cleanConsole();
        System.out.println("=== Menu Admin ===");
        String[] opcoesAdmin = {
            "🎵 Listar Músicas",
            "📀 Gerir Álbums",
            "📋 Gerir Playlists",
            "🔙 Voltar"
        };

        NewMenu adminMenu = new NewMenu(opcoesAdmin);

        adminMenu.setHandler(1, App::listarMusicas);
        adminMenu.setHandler(2, App::menuAlbum);
        adminMenu.setHandler(3, App::menuPlaylist);
        adminMenu.setHandler(4, App::menuInicial);

        adminMenu.run();
    }

    private static void listarMusicas() {
        cleanConsole();
        System.out.println("=== Lista de Músicas ===");
        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.\n");
            pauseForKeyPress();
            menuAdmin();
        } else {
            spotifum.getSongs().forEach((id, song) -> {
                System.out.println("ID: " + id);
                System.out.println("Título: " + song.getTitle());
                System.out.println("Artista: " + song.getArtist().getName());
                System.out.println("Gênero: " + song.getGenre());
                System.out.println("Duração: " + song.getDuration());
                System.out.println("Número de reproduções: " + song.getPlayCount());
            });
            pauseForKeyPress();
            menuAdmin();
        }
    }

    private static void menuAlbum() {
        cleanConsole();
        System.out.println("=== Menu Álbum ===");
        String[] opcoesAlbum = {
            "➕ Adicionar Música a Álbum",
            "📀 Criar Álbum",
            "❌ Remover Álbum",
            "📜 Listar Álbuns",
            "🔙 Voltar"
        };

        NewMenu albumMenu = new NewMenu(opcoesAlbum);

        albumMenu.setHandler(1, App::adicionarMusicaAlbum);
        albumMenu.setHandler(2, App::criarAlbum);
        albumMenu.setHandler(3, App::removerAlbum);
        albumMenu.setHandler(4, App::listarAlbuns);
        albumMenu.setHandler(5, App::menuAdmin);

        albumMenu.run();
    }

    private static void adicionarMusicaAlbum() {
        cleanConsole();
        System.out.print("Digite o ID do álbum: ");
        int albumID = Integer.parseInt(NewMenu.getScanner().nextLine());
        cleanConsole();

        Album album = spotifum.getAlbum(albumID);
        if (album == null) {
            System.out.println("Álbum não encontrado.\n");
            pauseForKeyPress();
            menuAlbum();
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
        menuAlbum();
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

        Album newAlbum = new Album(albumID, title, newArtist, publisher, year);
        spotifum.addAlbum(newAlbum);

        System.out.println("\nÁlbum criado com sucesso!\n");
        pauseForKeyPress();
        menuAlbum();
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
            menuAlbum();
        } else {
            System.out.println("Erro: Não existe um álbum com o ID " + albumID + ".\n");
            pauseForKeyPress();
            menuAlbum();
        }
    }
    
    private static void listarAlbuns() {
        cleanConsole();
        System.out.println("=== Lista de Álbuns ===");
        if (spotifum.getAlbums().isEmpty()) {
            System.out.println("Nenhum álbum encontrado.\n");
            pauseForKeyPress();
            menuAlbum();
        } else {
            spotifum.getAlbums().forEach((id, album) -> {
                System.out.println("- " + album.getTitle() + " (ID: " + id + ")");
                System.out.println("  Artista: " + album.getArtist().getName());
                System.out.println("  Editora: " + album.getPublisher());
                System.out.println("  Ano: " + album.getYear());
                System.out.println("  Número de músicas: " + album.getSongCount());
                System.out.println("  Duração total: " + album.getTotalDuration() + " segundos\n");
            });
            pauseForKeyPress();
            menuAlbum();
        }
    }

    public static void menuPlaylist() {
        cleanConsole();
        System.out.println("=== Menu Playlist ===");
        String[] opcoesPlaylist = {
            "❌ Remover Playlist",
            "📜 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu playlistMenu = new NewMenu(opcoesPlaylist);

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
            menuPlaylist();
        } else {
            System.out.println("Erro: Não existe uma playlist com o ID " + playlistID + ".\n");
            pauseForKeyPress();
            menuPlaylist();
        }
    }

    private static void listarPlaylists() {
        cleanConsole();
        System.out.println("=== Lista de Playlists ===");
        if (spotifum.getPlaylists().isEmpty()) {
            System.out.println("Nenhuma playlist encontrada.\n");
            pauseForKeyPress();
            menuPlaylist();
        } else {
            spotifum.getPlaylists().forEach((id, playlist) -> {
                System.out.println("- " + playlist.getName() + " (ID: " + id + ")");
                System.out.println("  Criador: " + playlist.getUser().getUsername());
                System.out.println("  Privacidade: " + playlist.getPrivacy());
                System.out.println("  Número de músicas: " + playlist.getSongCount());
                System.out.println("  Duração total: " + playlist.getTotalDuration() + " segundos\n");
            });
            pauseForKeyPress();
            menuPlaylist();
        }
    }

    // MENU DO UTILIZADOR

    private static void menuUtilizador() {
        cleanConsole();
        System.out.println("=== Menu Utilizador ===");
        String[] opcoesUtilizador = {
            "🎵 Listar Músicas",
            "📀 Listar Álbums",
            "📋 Listar Playlists",
            "🔙 Voltar"
        };

        NewMenu utilizadorMenu = new NewMenu(opcoesUtilizador);

        utilizadorMenu.setHandler(1, App::listarMusicas);
        utilizadorMenu.setHandler(2, App::listarAlbuns);
        utilizadorMenu.setHandler(3, App::listarPlaylists);
        utilizadorMenu.setHandler(4, App::menuInicial);

        utilizadorMenu.run();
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
