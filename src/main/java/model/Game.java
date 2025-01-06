package model;

import common.GameParameters;

public class Game extends Observable {
    private int playingTeam;


    public Game(GameParameters parameters) {
        super();
        playingTeam = 1;
    }

    public int getPlayingTeam() {
        return playingTeam;
    }

    public int switchPlayingTeam() {
        playingTeam = playingTeam == 1 ? 2 : 1;
        notifyObservers();
        return playingTeam;
    }


}
