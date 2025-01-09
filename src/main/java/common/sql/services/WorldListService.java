package common.sql.services;

import common.sql.DataManager;
import common.sql.ImageDataManager;
import model.WordList;

import java.util.ArrayList;
import java.util.List;


public class WorldListService {
    private final DataManager manager;

    public WordListService() {
        this.manager = DataManager.shared();
    }

    private List<WordList> getAllWordList() {
        return manager.fetch(WordList.class);
    }

    public WordList getWordListByTitle(String title) {
        List<WordList> wordLists = getAllWordList();
        for (WordList wordList : wordLists) {
            if (wordList.getTitle().equals(title)) {
                return wordList;
            }
        }
        return null;
    }

    public boolean alreadyContains(String title) {
        List<WordList> wordLists = getAllWordList();
        for (WordList wordList : wordLists) {
            if (wordList.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getAllWordListTitles() {
        List<WordList> wordLists = getAllWordList();
        List<String> titles = new ArrayList<>();
        for (WordList wordList : wordLists) {
            titles.add(wordList.getTitle());
        }
        return titles;
    }



}

