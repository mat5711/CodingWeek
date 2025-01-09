package model;

import common.sql.PlayerManager;
import common.sql.annotations.Column;
import common.sql.annotations.PersistentModel;

import java.io.Serializable;

@PersistentModel
public class Player implements Serializable {
    private static final long serialVersionUID = 6L;

    @Column(name = "id", primaryKey = true)
    private int id;

    @Column(name = "wonGamesAsSpy")
    private int wonGamesAsSpy;

    @Column(name = "wonGamesAsPlayer")
    private int wonGamesAsPlayer;

    private String name;
    private boolean isSpymaster;
    private Team team;

    public Player(String name, boolean isSpymaster) {
        this.name = name;
        this.isSpymaster = isSpymaster;
        this.id = PlayerManager.getNextAvailableId();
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

    public int getId() {
        return id;
    }

}
