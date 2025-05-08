package spotifum.main;

import spotifum.model.Album;
import spotifum.model.Artist;
import spotifum.model.Song;
import spotifum.service.Spotifum;


public class App {
    private static Spotifum spotifum = new Spotifum(); // Instância central do serviço Spotifum

    public static void main(String[] args) {
        cleanConsole();
        System.out.println(new App().getGreeting());
        menuInicial();
    }

    private static void menuInicial() {
        while (true) {
            cleanConsole();
            System.out.println("=== Menu Inicial ===");
            String[] opcoes = {
                "👨‍💼 Entrar como Admin",
                "👤 Entrar como Utilizador",
            };

            NewMenu menu = new NewMenu(opcoes);

            menu.setHandler(1, App::menuAdmin);
            menu.setHandler(2, () -> System.out.println("Opção 2: Entrar como Utilizador selecionada."));

            menu.run();
        }
    }

    public String getGreeting() {
        return "Spotifum";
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
        System.out.println("=== Lista de Músicas ===");
        if (spotifum.getSongs().isEmpty()) {
            System.out.println("Nenhuma música encontrada.");
        } else {
            spotifum.getSongs().forEach((id, song) -> {
                System.out.println("- " + song.getTitle() + " (ID: " + id + ")");
            });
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
        System.out.print("Digite o ID do álbum: ");
        int albumID = Integer.parseInt(NewMenu.getScanner().nextLine());

        Album album = spotifum.getAlbum(albumID);
        if (album == null) {
            System.out.println("Álbum não encontrado.");
            return;
        }

        int songID = spotifum.getSongs().size() + 1;

        System.out.print("Digite o nome da música: ");
        String songName = NewMenu.getScanner().nextLine();

        System.out.print("Digite o nome do artista: ");
        String artistName = NewMenu.getScanner().nextLine();

        Artist newArtist = spotifum.getOrCreateArtist(artistName);

        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine();

        System.out.print("Digite a letra da música: ");
        String lyrics = NewMenu.getScanner().nextLine();

        System.out.print("Digite a notação musical: ");
        String musicNotation = NewMenu.getScanner().nextLine();

        System.out.print("Digite o gênero da música: ");
        String stringGenre = NewMenu.getScanner().nextLine();
        Song.Genre genre;
        try {
            genre = Song.Genre.valueOf(stringGenre.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Gênero inválido. Usando gênero padrão: POP.");
            genre = Song.Genre.POP;
        }

        System.out.print("Digite a duração da música (em segundos): ");
        int duration = Integer.parseInt(NewMenu.getScanner().nextLine());

        Song song = new Song(songID, album.getTitle(), songName, newArtist, publisher, lyrics, musicNotation, genre, duration, 0);

        album.addSong(song);
        spotifum.addSong(song);
        System.out.println("Música adicionada ao álbum com sucesso!");
    }

    private static void criarAlbum() {
        System.out.print("Digite o ID do álbum para criar: ");
        int albumID = Integer.parseInt(NewMenu.getScanner().nextLine());

        if (spotifum.getAlbum(albumID) != null) {
            System.out.println("Álbum com este ID já existe.");
            return;
        }

        System.out.print("Digite o título do álbum: ");
        String title = NewMenu.getScanner().nextLine();

        System.out.print("Digite o nome do artista: ");
        String artist = NewMenu.getScanner().nextLine();

        System.out.print("Digite o nome da editora: ");
        String publisher = NewMenu.getScanner().nextLine();

        System.out.print("Digite o ano de lançamento: ");
        int year = Integer.parseInt(NewMenu.getScanner().nextLine());

        Album newAlbum = new Album(albumID, title, artist, publisher, year);
        spotifum.addAlbum(newAlbum);

        System.out.println("Álbum criado com sucesso!");
    }

    private static void removerAlbum() {
        System.out.print("Digite o ID do álbum para remover: ");
        int albumID = Integer.parseInt(NewMenu.getScanner().nextLine());

        try {
            spotifum.removeAlbum(albumID); // Supondo que este método lance uma exceção se o álbum não for encontrado
            System.out.println("Álbum removido com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ocorreu um erro inesperado ao tentar remover o álbum.");
        }
    }

    private static void listarAlbuns() {
        System.out.println("=== Lista de Álbuns ===");
        if (spotifum.getAlbums().isEmpty()) {
            System.out.println("Nenhum álbum encontrado.");
        } else {
            spotifum.getAlbums().forEach((id, album) -> {
                System.out.println("- " + album.getTitle() + " (ID: " + id + ")");
            });
        }
    }

    public static void menuPlaylist() {
        // cleanConsole();
        // System.out.println("=== Menu Playlist ===");
        // String[] opcoesPlaylist = {
        //     "➕ Adicionar Música a Playlist",
        //     "➕ Criar Playlist",
        //     "❌ Remover Playlist",
        //     "📜 Listar Playlists",
        //     "🔙 Voltar"
        // };

        // NewMenu playlistMenu = new NewMenu(opcoesPlaylist);

        // playlistMenu.setHandler(1, App::adicionarMusicaPlaylist);
        // playlistMenu.setHandler(2, App::criarPlaylist);
        // playlistMenu.setHandler(3, App::removerPlaylist);
        // playlistMenu.setHandler(4, App::listarPlaylists);
        // playlistMenu.setHandler(5, App::menuAdmin);

        // playlistMenu.run();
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
}
