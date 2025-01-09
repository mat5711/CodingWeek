package common.sql;

import java.util.Arrays;
import java.util.List;

public class Test {
    public static void main(String[] args) {
        DataManager dataManager = DataManager.shared();

        try {
            // Notez que maintenant on utilise juste WordList au lieu de DataManager.WordList
            WordList wordList = new WordList(
                    "Test2",
                    Arrays.asList("Bonjour", "alpahbet", "alpahbet")
            );
            dataManager.save(wordList);
//
//            WordList found = dataManager.findById(WordList.class, wordList.getId());
//            if (found != null) {
//                System.out.println("Liste trouvée: " + found.getTitle());
//                System.out.println("Mots: " + found.getWords());
//            }




            System.out.println( "In main :" +  Arrays.toString(WordList.class.getAnnotations()));


            List<WordList> allLists = dataManager.fetch(WordList.class);
            System.out.println("\nToutes les listes :");
            for (WordList wl : allLists) {
                System.out.println("- " + wl.getTitle() + ": " + wl.getWords());
            }

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
