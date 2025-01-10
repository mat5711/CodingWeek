package common;

import model.*;

import java.util.ArrayList;
import java.util.List;

public class AiStrategy {

    private boolean justReceivedHint;

    private String receivedHint;
    private int receivedHintCount;

    private List<DuoGameCard> cardsToClickOn;

    private DuoGame game;

    private LLMClient client;

    public AiStrategy(DuoGame game) {
        justReceivedHint = false;
        receivedHint = "";
        cardsToClickOn = new ArrayList<>();
        this.game = game;

        client = new LLMClient();

    }

    public void setJustReceivedHint(boolean b) {
        //System.out.println("setJustReceivedHint " + b);
        justReceivedHint = b;
    }

    public void setReceivedHint(String hint, int count) {
        receivedHint = hint;
        receivedHintCount = count;
    }

    public record AiAction(String action) {
    }

    ;

    /**
     * Renvoie ce qu'il faut faire selon l'état actuel :
     * - transformer un indice en une liste de cartes sur lesquelles cliquer
     * - cliquer sur une case
     * - transformer une liste de cases en indice
     *
     * @return
     */
    public AiAction actionToDo() {
        if (game.isGameOver().isOver()) {
            return new AiAction("nothing");
        }
        if (justReceivedHint) {
            return new AiAction("transformHint");
        } else {
            if (cardsToClickOn.size() > 0) {
                return new AiAction("clickOnCard");
            } else {
                return new AiAction("boardToHint");
            }
        }
    }

    public AiAction act() {
        AiAction action = actionToDo();
        //System.out.println(action.action());
        switch (action.action()) {
            case "transformHint" -> {
                transformHint();
            }
            case "clickOnCard" -> {
                clickOnCard();
            }
            case "boardToHint" -> {
                boardToHint();
            }
            case "nothing" -> {
                // do nothing
            }
        }
        return action;
    }

    /**
     * Transforme l'indice reçu en une liste de cartes sur lesquelles cliquer
     */
    public void transformHint() {
        //System.out.println("transformHint");
        justReceivedHint = false;
        cardsToClickOn = new ArrayList<>();
        List<String> currentAvailableStrings = game.getGrid().getAvailableStrings();
        String prompt = "Tu es un joueur dans le jeu Code Names. Ton rôle est de trouver un ENSEMBLE DE MOTS (exemple : 'mot1;mot2;mot3' | autre exemple : 'mot1') parmi une liste de mot en trouvant ceux qui sont le plus proches de l'indice donné. Tu dois trouver AU MAXIMUM " + receivedHintCount + " mots. L'INDICE est : " + receivedHint + ". Et tu dois choisir parmi les mots suivants : " + currentAvailableStrings;
        try {
            String response = client.sendPrompt(prompt);
            //System.out.println("response = " + response);
            String[] words = response.split(";");
            // clean the response
            words[words.length - 1] = words[words.length - 1].replace("\n", "");

            for (String word : words) {
                for (int i = 0; i < game.getGrid().getRows(); i++) {
                    for (int j = 0; j < game.getGrid().getCols(); j++) {
                        if (game.getGrid().getGrid().get(i).get(j).getWord().equals(word)) {
                            cardsToClickOn.add(game.getGrid().getGrid().get(i).get(j));
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clickOnCard() {
        if (cardsToClickOn.size() > 0) {
            DuoGameCard card = cardsToClickOn.get(0);
            cardsToClickOn.remove(0);
            Integer res = game.onPlayerClicked(card.getRow(), card.getCol());
        }
    }

    /**
     * Transforme un ensemble de cartes en un hint et nombre de mots à trouver
     */
    public void boardToHint() {
        // AI logic
        List<String> currentAvailableStrings = game.getGrid().getGreenStringsByNumberNotRevealed(2);
        // retirer ceux qui sont déjà découverts

        String prompt = "Tu es un joueur dans le jeu Code Names. Ton rôle est de donner un INDICE et un NOMBRE DE MOTS (au format : INDICE;NOMBRE, exemple : 'voiture;3', il est TRES IMPORTANT que tu respectes ce format avec les points virgules intermédiaires) à trouver parmi une liste de mot en trouvant ceux qui sont le plus proches de l'indice donné. Trouve l'indice qui permet donc de représenter le plus de mots de la liste SANS QUE CE MOT APPARTIENNE A CELLE CI. Tu dois créer l'indice et le nombre de mot grâce aux mots suivants : " + currentAvailableStrings;
        try {
            String response = client.sendPrompt(prompt);
            //System.out.println("response = " + response);
            // {"content":"Altitude;2\n","role":"assistant"}
            String[] words = response.split(";");
            // clean the response
            words[1] = words[1].replace("\n", "");
            game.sendCurrentHint(words[0], Integer.parseInt(words[1]));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
