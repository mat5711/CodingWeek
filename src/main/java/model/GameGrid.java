package model;

import java.util.ArrayList;
import java.util.List;

public class GameGrid {
    private int rows;
    private int cols;
    private List<List<GameGridCell>> grid;

    public GameGrid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new ArrayList<>();

        //Initialisation de toutes les cases de la grilles
        for (int row = 0; row < rows; row++) {
            List<GameGridCell> rowCells = new ArrayList<>();
            for (int col = 0; col < cols; col++) {
                rowCells.add(new GameGridCell(row, col, ""));
            }
            grid.add(rowCells);
        }
    }

    public List<List<GameGridCell>> getGrid() {return grid;}

    public int getRows() {return rows;}

    public int getCols() {return cols;}

    public GameGridCell getCell(int row, int col) {return grid.get(row).get(col);}






}
