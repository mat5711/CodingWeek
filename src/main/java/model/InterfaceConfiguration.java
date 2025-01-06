package model;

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



}
