package model;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 6L;

    private String name;
    private boolean isSpymaster;
    private Team team;

    public Player(String name, boolean isSpymaster) {
        this.name = name;
        this.isSpymaster = isSpymaster;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public String getName() {
        return name;
    }

    public boolean isSpymaster() {
        return isSpymaster;
    }

    public Team getTeam() {
        return team;
    }

}
