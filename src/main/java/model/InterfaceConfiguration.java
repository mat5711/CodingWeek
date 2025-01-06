package model;

import java.util.HashMap;

public class InterfaceConfiguration {
    private static InterfaceConfiguration shared;

    public static InterfaceConfiguration getShared() {
        if (shared == null) {
            shared = new InterfaceConfiguration();
        }
        return shared;
    }
    private static final class Window {
        static final int WINDOW_WIDTH = 620;
        static final int WINDOW_HEIGHT = 360;

    }

    private static final class Game {
        static final String GAME_TITLE = "CodeName";
    }


    public int getWindowWidth() {return Window.WINDOW_WIDTH;}
    public int getWindowHeight() {return Window.WINDOW_HEIGHT;}
    public String getGameTitle() {return Game.GAME_TITLE;}


    public String getStringColorBasedOnCardType(CardType type) {
        HashMap<CardType, String> mapper = new HashMap<>();
        mapper.put(CardType.BLUE_AGENT, "#0000ff");
        mapper.put(CardType.RED_AGENT, "#ff0000");
        mapper.put(CardType.ASSASSIN, "#eeeeee");
        mapper.put(CardType.NEUTRAL, "#555555");

        if (mapper.containsKey(type)) {
            return mapper.get(type);
        } else {
            return "#000000";
        }
    }

}
