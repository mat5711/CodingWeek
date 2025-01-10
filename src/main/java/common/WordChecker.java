package common;

import java.util.regex.Pattern;

/**
 * Classe utilitaire permettant de vérifier la validité d'un mot que ce soit en tant qu'indice ou en tant que mot
 * sur une carte
 */
public class WordChecker {

    /**
     * Vérifie si une chaîne correspond à un mot valide.
     * Un mot valide est une suite de caractères sans espaces ni caractères spéciaux,
     * mais avec des accents comme é, è, à, ç, ê, etc.
     *
     * @param input la chaîne à vérifier.
     * @return true si la chaîne est un mot valide, false sinon.
     */
    public static boolean isValidWord(String input) {
        if (input == null || input.isEmpty()) {
            return false; // Null ou chaîne vide invalide
        }

        // Expression régulière pour vérifier les caractères autorisés
        String regex = "^[a-zA-ZÀ-ÖØ-öø-ÿœŒ]+$";
        Pattern pattern = Pattern.compile(regex);

        return pattern.matcher(input).matches();
    }

}
