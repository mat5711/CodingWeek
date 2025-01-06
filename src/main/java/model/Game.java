package model;

import common.GameParameters;

public class Game extends Observable {
    private int playingTeam;

    private GameParameters parameters;
    private GameGrid grid;
    

    public Game(GameParameters parameters) {
        super();
        playingTeam = 1;
        this.parameters = parameters;

        int gridSize = parameters.getGridSizeInt();
        String thematic = parameters.getThemeListText();
        grid = new GameGrid(gridSize, gridSize, thematic);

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
