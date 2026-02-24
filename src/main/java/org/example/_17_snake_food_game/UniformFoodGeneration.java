package org.example._17_snake_food_game;

public class UniformFoodGeneration implements FoodStrategy {
    @Override
    public void generateFood(Board board) {
        // Logic to pick a random EMPTY cell and set type to FOOD
        int r = (int)(Math.random() * board.getRows());
        int c = (int)(Math.random() * board.getCols());
        board.getCells()[r][c].setType(Cell.CellType.FOOD);
    }
}

interface FoodStrategy {
    void generateFood(Board board);
}
