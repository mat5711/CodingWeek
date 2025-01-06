package model;

public class Player {
    private String name;
    private boolean isSpymaster;
    private Team team;

    public Player(String name, boolean isSpymaster, Team team) {
        this.name = name;
        this.isSpymaster = isSpymaster;
        this.team = team;
    }

    public String getName() {return name;}
    public boolean isSpymaster() {return isSpymaster;}
    public Team getTeam() {return team;}
    
}
