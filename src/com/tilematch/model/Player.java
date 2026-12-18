package tilematch.model;

public class Player {
    private int playerId;
    private String playerName;
    private String password;

    public Player(int playerId, String playerName, String password){
        this.playerId = playerId;
        this.playerName = playerName;
        this.password = password;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getPassword() {
        return password;
    }

}
