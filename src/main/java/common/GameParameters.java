package common;

import model.Hourglass;
import model.Player;
import model.Team;

import java.io.Serializable;
import java.util.List;

public class GameParameters implements Serializable {

    private static final long serialVersionUID = 3L;

    private int numberPlayersInt;
    private int gridSizeInt;
    private String themeListText;
    private boolean checkBoxClickedSpy;
    private boolean checkBoxClickedPlayer;
    private Integer reflexionTimeIntSpy;
    private Integer reflexionTimeIntPlayer;
    private Hourglass hourglassSpy;
    private Hourglass hourglassPlayer;
    private List<Player> bluePlayers;
    private List<Player> redPlayers;


    /**
     * Détermine s'il s'agit d'une partie avec des mots ou des images
     * Vaut vrai si la partie est en mode mot, faux si elle est en mode image
     */
    private boolean wordMode;

    public GameParameters(int numberPlayersInt, int gridSizeInt, String themeListText, boolean checkBoxClickedSpy,
                          boolean checkBoxClickedPlayer, Integer reflexionTimeIntSpy, Integer reflexionTimeIntPlayer,
                          Hourglass hourglassSpy, Hourglass hourglassPlayer, boolean wordMode,
                          List<Player> bluePlayers, List<Player> redPlayers) {
        this.numberPlayersInt = numberPlayersInt;
        this.gridSizeInt = gridSizeInt;
        this.themeListText = themeListText;
        this.checkBoxClickedSpy = checkBoxClickedSpy;
        this.checkBoxClickedPlayer = checkBoxClickedPlayer;
        this.reflexionTimeIntSpy = reflexionTimeIntSpy;
        this.reflexionTimeIntPlayer = reflexionTimeIntPlayer;
        this.hourglassSpy = hourglassSpy;
        this.hourglassPlayer = hourglassPlayer;
        this.wordMode = wordMode;
        this.bluePlayers = bluePlayers;
        this.redPlayers = redPlayers;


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

    public boolean isCheckBoxClickedSpy() {
        return this.checkBoxClickedSpy;
    }

    public boolean isCheckBoxClickedPlayer() {
        return this.checkBoxClickedPlayer;
    }

    public Integer getReflexionTimeIntSpy() {
        return this.reflexionTimeIntSpy;
    }

    public Integer getReflexionTimeIntPlayer() {
        return this.reflexionTimeIntPlayer;
    }

    public Hourglass getHourglassSpy() {
        return this.hourglassSpy;
    }

    public Hourglass getHourglassPlayer() {
        return this.hourglassPlayer;
    }


    public List<Player> getBluePlayers() {
        return this.bluePlayers;
    }

    public List<Player> getRedPlayers() {
        return this.redPlayers;
    }

    /**
     * Permet de récupérer le booléen wordMode
     * @return Le booléen wordMode
     */
    public boolean getWordMode() {
        return this.wordMode;
    }
}
