package common;

import model.Hourglass;
import model.Player;

import java.io.Serializable;
import java.util.List;

public class DuoGameParameters implements Serializable {

    private static final long serialVersionUID = 3L;

    private int gridSizeInt;
    private String themeListText;
    private boolean AIAsSecondPlayer;
    private Player firstPlayer;
    private Player secondPlayer;

    public DuoGameParameters(int gridSizeInt, String themeListText, boolean AIAsSecondPlayer, Player firstPlayer, Player secondPlayer) {
        this.gridSizeInt = gridSizeInt;
        this.themeListText = themeListText;
        this.AIAsSecondPlayer = AIAsSecondPlayer;
        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;

    }

    public int getGridSizeInt() {
        return this.gridSizeInt;
    }

    public String getThemeListText() {
        return this.themeListText;
    }

    public boolean getAIAsSecondPlayer() {
        return this.AIAsSecondPlayer;
    }

    public Player getFirstPlayer() {
        return this.firstPlayer;
    }

    public Player getSecondPlayer() {
        return this.secondPlayer;
    }


}
