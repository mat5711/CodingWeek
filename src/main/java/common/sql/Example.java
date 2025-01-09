package common.sql;



import common.sql.annotations.PersistentModel;
import common.sql.annotations.Column;

import java.util.ArrayList;
import java.util.List;



@PersistentModel
public class Example {
    @Column(name = "id", primaryKey = true)
    private Long id;

    @Column(name = "title")
    private String title;

    private List<String> words;

    public Example() {
        this.words = new ArrayList<>();
    }

    public Example(String title, List<String> words) {
        this.title = title;
        this.words = new ArrayList<>(words);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getWords() { return words; }
    public void setWords(List<String> words) { this.words = new ArrayList<>(words); }
}
