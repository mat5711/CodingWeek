package model;

import common.sql.DataManager;
import common.sql.annotations.Column;
import common.sql.annotations.PersistentModel;

import java.io.Serializable;

@PersistentModel
public class Player implements Serializable {
    private static final long serialVersionUID = 6L;

    @Column(name = "id", primaryKey = true)
    private Long id;

    @Column(name = "wonGamesAsSpy")
    private int wonGamesAsSpy;

    @Column(name = "wonGamesAsPlayer")
    private int wonGamesAsPlayer;

    @Column(name = "amountOfGamesPlayed")
    private int amountOfGamesPlayed;

    @Column(name = "name")
    private String name;

    /**
     * Null si le joueur n'est pas en partie
     * true/false si en partie, selon son rôle
     */
    private Boolean isSpymaster;
    private Team team;

    public Player() {
        name = null;
    }

    public Player(String name) {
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
