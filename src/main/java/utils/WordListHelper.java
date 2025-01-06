package utils;

import java.io.File;
import java.util.Objects;

/**
 * Classe permettant de récupèrer le numéro maximun présent dans le dossier /ressources/wordlists afin
 * de sauvegarder les wordlists avec un identifiant unique
 */
public class WordListHelper {

    /**
     * Retrouve l'identifiant le plus haut dans le dossier /ressources/wordlists
     * @return L'identifiant le plus
     */
   public static int getMaxIntegerWordlists(){
       String directoryPath = "src/main/resources/wordlists"; // Chemin relatif à partir du root des ressources
       File directory = new File(directoryPath);

       if (!directory.exists() || !directory.isDirectory()) {
           System.err.println("Le répertoire " + directoryPath + " n'existe pas ou n'est pas un répertoire.");
           return -1;
       }

       int maxInteger = -1;

       // Parcours des fichiers dans le répertoire
       for (File file : Objects.requireNonNull(directory.listFiles())) {
           String fileName = file.getName();

           // Vérification du format <integer>.json
           if (fileName.matches("\\d+\\.json")) {
               int currentInteger = Integer.parseInt(fileName.replace(".json", ""));
               maxInteger = Math.max(maxInteger, currentInteger);
           }
       }

       return maxInteger;
   }
}
