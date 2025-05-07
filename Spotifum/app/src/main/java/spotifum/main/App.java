package spotifum.main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import spotifum.model.Album;
import spotifum.model.Song;

public class App {
    private static List<Song> musicas = new ArrayList<>(); // Lista de músicas
    private static Map<String, Album> albuns = new HashMap<>(); // Mapa de álbuns com suas músicas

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
                "❌ Sair"
            };

            NewMenu menu = new NewMenu(opcoes);

            menu.setHandler(1, App::menuAdmin);
            menu.setHandler(2, () -> System.out.println("Opção 2: Entrar como Utilizador selecionada."));
            menu.setHandler(3, () -> {
                System.out.println("Saindo do programa...");
                System.exit(0); // Encerra o programa
            });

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
            "🎵 Gerir Músicas",
            "📀 Gerir Álbums",
            "📋 Gerir Playlists",
            "🔙 Voltar"
        };

        NewMenu adminMenu = new NewMenu(opcoesAdmin);

        adminMenu.setHandler(1, App::menuMusica);
        adminMenu.setHandler(2, App::menuAlbum);
        adminMenu.setHandler(3, App::menuPlaylist);
        adminMenu.setHandler(4, App::menuInicial);

        adminMenu.run();
    }

    private static void menuMusica() {
        cleanConsole();
        System.out.println("=== Menu Música ===");
        String[] opcoesMusica = {
            "➕ Adicionar Música",
            "➖ Remover Música",
            "📜 Listar Músicas",
            "🔙 Voltar"
        };

        NewMenu musicaMenu = new NewMenu(opcoesMusica);

        musicaMenu.setHandler(1, App::adicionarMusica);
        musicaMenu.setHandler(2, App::removerMusica);
        musicaMenu.setHandler(3, App::listarMusicas);
        musicaMenu.setHandler(4, App::menuAdmin);

        musicaMenu.run();
    }

    private static void adicionarMusica() {
        // System.out.print("Digite o nome da música para adicionar: ");
        // String musica = NewMenu.getScanner().nextLine();
        // musicas.add(musica);
        // System.out.println("Música adicionada com sucesso!");
    }

    private static void removerMusica() {
        System.out.print("Digite o nome da música para remover: ");
        String musica = NewMenu.getScanner().nextLine();
        if (musicas.remove(musica)) {
            System.out.println("Música removida com sucesso!");
        } else {
            System.out.println("Música não encontrada.");
        }
    }

    private static void listarMusicas() {
        // System.out.println("=== Lista de Músicas ===");
        // if (musicas.isEmpty()) {
        //     System.out.println("Nenhuma música encontrada.");
        // } else {
        //     for (String musica : musicas) {
        //         System.out.println("- " + musica);
        //     }
        // }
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
        String albumID = NewMenu.getScanner().nextLine();

        // Verifica se o álbum existe no mapa
        Album album = albuns.get(albumID);
        if (album == null) {
            System.out.println("Álbum não encontrado.");
            return;
        }

        System.out.print("Digite o ID da música: ");
        String songID = NewMenu.getScanner().nextLine();

        // Verifica se a música existe na lista de músicas
        Song song = musicas.stream()
                .filter(m -> Integer.toString(m.getId()).equals(songID))
                .findFirst()
                .orElse(null);

        if (song == null) {
            System.out.println("Música não encontrada.");
            return;
        }

        // Adiciona a música ao álbum utilizando o método da classe Album
        album.addSong(song);
        System.out.println("Música adicionada ao álbum com sucesso!");
    }

    private static void criarAlbum() {
        System.out.print("Digite o ID do álbum para criar: ");
        String albumID = NewMenu.getScanner().nextLine();

        if (albuns.containsKey(albumID)) {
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
        int year;
        try {
            year = Integer.parseInt(NewMenu.getScanner().nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Ano inválido. Tente novamente.");
            return;
        }

        // Cria um novo álbum e adiciona ao mapa
        Album novoAlbum = new Album(Integer.parseInt(albumID), title, artist, publisher, year);
        albuns.put(albumID, novoAlbum);

        System.out.println("Álbum criado com sucesso!");
    }

    private static void removerAlbum() {
        System.out.print("Digite o nome do álbum para remover: ");
        String album = NewMenu.getScanner().nextLine();
        if (albuns.remove(album) != null) {
            System.out.println("Álbum removido com sucesso!");
        } else {
            System.out.println("Álbum não encontrado.");
        }
    }

    private static void listarAlbuns() {
        System.out.println("=== Lista de Álbuns ===");
        if (albuns.isEmpty()) {
            System.out.println("Nenhum álbum encontrado.");
        } else {
            albuns.forEach((albumID, album) -> {
                System.out.println("- Álbum: " + album.getTitle() + " (ID: " + albumID + ")");
                System.out.println("  Artista: " + album.getArtist());
                System.out.println("  Músicas:");
                if (album.getSongs().isEmpty()) {
                    System.out.println("    Nenhuma música adicionada.");
                } else {
                    for (Song musica : album.getSongs()) {
                        System.out.println("    * " + musica.getTitle() + " - " + musica.getArtist());
                    }
                }
            });
        }
    }

    private static void menuPlaylist() {
        cleanConsole();
        System.out.println("=== Menu Playlist ===");
        String[] opcoesPlaylist = {
            "➕ Adicionar Música a Playlist",
            "📋 Criar Playlist",
            "📜 Listar Playlists",
            "❌ Remover Playlist",
            "🔙 Voltar"
        };

        NewMenu playlistMenu = new NewMenu(opcoesPlaylist);

        playlistMenu.setHandler(1, App::adicionarMusicaPlaylist);
        playlistMenu.setHandler(2, App::criarPlaylist);
        playlistMenu.setHandler(3, App::listarPlaylist);
        playlistMenu.setHandler(4, App::removerPlaylists);
        playlistMenu.setHandler(5, App::menuAdmin);

        playlistMenu.run();
    }

    // Adicionar música a playlist
    private static void adicionarMusicaPlaylist(){
        // System.out.print("Digite o nome da playlist: ");
        // String playlist = NewMenu.getScanner().nextLine();
        // if (!albuns.containsKey(playlist)) {
        //     System.out.println("Playlist não encontrada.");
        //     return;
        // }
        // System.out.print("Digite o nome da música para adicionar à playlist: ");
        // String musica = NewMenu.getScanner().nextLine();
        // albuns.get(playlist).add(musica);
        // System.out.println("Música adicionada à playlist com sucesso!");
    }

    // Criar playlist
    private static void criarPlaylist() {
        // System.out.print("Digite o nome da playlist para criar");
        // String playlist = NewMenu.getScanner().nextLine();
        // if (albuns.containsKey(playlist)){
        //     System.out.print("Playlist já existe.");
        //     return;
        // }
        // System.out.print("Playlist criada com sucesso!");
        // albuns.put(playlist, new ArrayList<>());
    }

    // Listar playlists
    private static void listarPlaylist(){
        // System.out.print("=== Lista de Playlists ===");
        // if(albuns.isEmpty()){
        //     System.out.print("Nenhuma playlist encontrada.");
        // } else {
        //     albuns.forEach((playlist, musicas) -> {
        //         System.out.print("- " + playlist + " (Músicas: " + musicas.size() + ")");
        //         for (String musica : musicas) {
        //             System.out.print("  * " + musica);
        //         }
        //     });
        // }
    }

    // Remover playlists
    private static void removerPlaylists() {
        System.out.print("Digite o nome da playlist para remover: ");
        String playlist = NewMenu.getScanner().nextLine();
        if (albuns.remove(playlist) != null) {
            System.out.print("Playlist removida com sucesso!");
        } else {
            System.out.print("Playlist não encontrada.");
        }
    }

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
