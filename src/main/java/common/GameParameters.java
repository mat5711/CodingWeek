package common;

import model.Hourglass;

public class GameParameters {


    private int numberPlayersInt;
    private int gridSizeInt;
    private String themeListText;
    private boolean checkBoxClicked;
    private Integer reflexionTimeInt;
    private Hourglass hourglass;

    public GameParameters(int numberPlayersInt, int gridSizeInt, String themeListText, boolean checkBoxClicked, Integer reflexionTimeInt, Hourglass hourglass) {
        this.numberPlayersInt = numberPlayersInt;
        this.gridSizeInt = gridSizeInt;
        this.themeListText = themeListText;
        this.checkBoxClicked = checkBoxClicked;
        this.reflexionTimeInt = reflexionTimeInt;
        this.hourglass = hourglass;
    }

    public int getNumberPlayersInt() {
        return this.numberPlayersInt;
    }

    public int getGridSizeInt() {
        return this.gridSizeInt;
    }

    public String getThemeListText() {
        return this.themeListText;
    }

    public boolean getCheckBoxClicked() {
        return this.checkBoxClicked;
    }

    public int getReflexionTimeInt() {
        return this.reflexionTimeInt;
    }

    public Hourglass getHourglass() {
        return hourglass;
    }
}
