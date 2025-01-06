package model;

import common.GameParameters;

public class Game {
    private int playingTeam;


    public Game(GameParameters parameters) {
        playingTeam = 1;
    }

    public int getPlayingTeam() {
        return playingTeam;
    }

    public int switchPlayingTeam() {
        playingTeam = playingTeam == 1 ? 2 : 1;
        return playingTeam;
    }


}
