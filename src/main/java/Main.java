
import gameInterface.MainApp;
import javafx.application.Application;
import model.LLMClient;


public class Main {
    public static void main(String[] args) {
        // hello world java fx application !
//        LLMClient client = new LLMClient("aled");
//        try {
//            System.out.println(client.sendPrompt("Tu es maître du jeu au jeu code names. Ton rôle est de trouver parmi une liste que je vais te donner un indice EN UN SEUL MOT (très important) qui n'est pas l'un des mots de la liste qui permet de représenter le plus de mot de celle-ci. Donne aussi le nombre de mots que tu essayes de faire deviner. Le format à respecter est le suivant : 'INDICE;nombre'. Voici la liste: rouge, vert, voiture"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        Application.launch(MainApp.class, args);

    }
}
