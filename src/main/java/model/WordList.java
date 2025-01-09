package model;


import common.sql.annotations.Column;
import common.sql.annotations.PersistentModel;

import java.util.ArrayList;
import java.util.List;


@PersistentModel
public class WordList implements CollectionList {
    @Column(name = "id", primaryKey = true)
    private Long id;

    @Column(name = "title")
    private String title;

    private List<String> words;

    public WordList() {
        this.words = new ArrayList<>();
    }

    public WordList(String title, List<String> words) {
        this.title = title;
        this.words = new ArrayList<>(words);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getWords() { return words; }
    public void setWords(List<String> words) { this.words = new ArrayList<>(words); }
    public List<String> getIds() { return words; }
}
