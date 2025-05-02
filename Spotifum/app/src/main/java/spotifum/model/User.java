package spotifum.model;

import java.util.HashMap;
import java.util.Map;

public abstract class User {

    public enum SubscriptionPlan {
        FREE, // Plano gratuito
        PREMIUM_BASE, // Plano premium base
        PREMIUM_TOP // Plano premium top
    };

    private int username; // Identificador único do utilizador
    private String name; // Nome do utilizador
    private String email; // Email do utilizador
    private String address; // Endereço do utilizador
    private int points; // Pontos acumulados pelo utilizador
    private SubscriptionPlan plan; // Plano de subscrição do utilizador
    private Map<Integer, Integer> songPlayCounts; // Estatísticas de reprodução por música

    // Construtor padrão
    public User() {
        this.username = 0;
        this.name = "";
        this.email = "";
        this.address = "";
        this.points = 0; // Pontos iniciais
        this.plan = null;
        this.songPlayCounts = new HashMap<>();
    }
    // Construtor com parâmetros
    public User(int username, String name, String email, String address, SubscriptionPlan plan) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.address = address;
        this.points = 0; // Pontos iniciais
        this.plan = plan;
        this.songPlayCounts = new HashMap<>();
    }

    // Getters e Setters
    public int getUsername() {
        return username;
    }

    public void setUsername(int username) {
        this.username = username;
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

    // Métodos para estatísticas de reprodução
    public void addPlayCount(int idSong) {
        songPlayCounts.put(idSong, songPlayCounts.getOrDefault(idSong, 0) + 1);
    }

    public int getTotalPlayCount() {
        return songPlayCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getPlayCountForSong(int idSong) {
        return songPlayCounts.getOrDefault(idSong, 0);
    }
    
    // Método para simular reprodução de conteúdo
    public void playContent(String content) {
        if (plan.allowsPlayback()) {
            System.out.println("Playing: " + content);
            addPlayCount(content.hashCode()); // Usando hashCode para simular username da música
        } else {
            System.out.println("Playback not allowed for your plan.");
        }
    }

    // Método para calcular pontos com base no plano do utilizador
    public void calculatePoints(int songsPlayed) {
        switch (plan) {
            case FREE:
                addPoints(songsPlayed * 5); // Free: 5 pontos por música
                break;
            case PREMIUM_BASE:
                addPoints(songsPlayed * 10); // PremiumBase: 10 pontos por música
                break;
            case PREMIUM_TOP:
                if (points == 0) {
                    addPoints(100); // PremiumTop: 100 pontos iniciais
                }
                addPoints((int) (songsPlayed * (points * 0.025))); // 2.5% dos pontos acumulados por música
                break;
            default:
                System.out.println("Plano desconhecido. Não foi possível calcular os pontos.");
        }
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', name='" + name + "', email='" + email + "', address='" + address + "', points=" + points + ", plan=" + plan + "}";
    }
}