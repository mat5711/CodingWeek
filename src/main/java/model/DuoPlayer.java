package model;

import common.sql.DataManager;
import common.sql.annotations.Column;
import common.sql.annotations.PersistentModel;

import java.io.Serializable;

public class DuoPlayer implements Serializable {
    private static final long serialVersionUID = 6L;

    private Long id;

    private int wonGamesAsSpy;

    private int wonGamesAsPlayer;

    private int amountOfGamesPlayed;

    private String name;

    /**
     * Null si le joueur n'est pas en partie
     * true/false si en partie, selon son rôle
     */
    private Boolean isSpymaster;
    private Team team;

    public DuoPlayer() {
        name = null;
    }

    public DuoPlayer(String name) {
        this.name = name;
        this.isSpymaster = null;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public String getName() {
        return name;
    }

    public Boolean isSpymaster() {
        return isSpymaster;
    }

    public void setSpymaster(Boolean spymaster) {
        isSpymaster = spymaster;
    }

    public Team getTeam() {
        return team;
    }

    public Long getId() {
        return id;
    }

    /**
     * Lorsqu'une partie est gagnée, incrémenter le nombre de parties gagnées
     */
    public void win()  {
        amountOfGamesPlayed++;
        if (isSpymaster) {
            wonGamesAsSpy++;
        } else {
            wonGamesAsPlayer++;
        }
        DataManager.getInstance().save(this);
    }

    /**
     * Lorsqu'une partie est perdue, incrémenter le nombre de parties jouées
     */
    public void lose() {
        amountOfGamesPlayed++;
        DataManager.getInstance().save(this);
    }

    public int getWonGamesAsSpy() {
        return wonGamesAsSpy;
    }

    public int getWonGamesAsPlayer() {
        return wonGamesAsPlayer;
    }

    public int getAmountOfGamesPlayed() {
        return amountOfGamesPlayed;
    }



}
