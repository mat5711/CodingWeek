package common;

import org.json.JSONObject;

/**
 * Classe contenant une fonction qui permet dé vérifier
 * la comptabilité d'un fichier JSON avec le jeu
 */
public class JsonValidator {

    /**
     * Vérifie si le fichier JSON dont le contenu est passé en paramètre
     * est bien compatible avec notre jeu. C'est-à-dire qu'il ait exactement les mêmes champs
     * @param jsonContent Le contenu du fichier JSON
     * @return Vrai si le JSON est compatible avec notre jeu, faux sinon
     */
    public static boolean isValidJson(String jsonContent) {
        try {
            // Convertir la chaîne en objet JSON
            JSONObject jsonObject = new JSONObject(jsonContent);

            // Vérifier que l'objet contient uniquement les champs "items" et "title"
            return jsonObject.has("items") &&
                    jsonObject.has("title") &&
                    jsonObject.length() == 2; // S'assurer qu'il n'y a pas d'autres champs
        } catch (Exception e) {
            // Retourner faux en cas d'erreur (ex. si le JSON est mal formé)
            return false;
        }
    }
}
