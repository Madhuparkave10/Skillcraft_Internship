/**
 * Core Sudoku solving logic shared by the CLI and web server.
 */
public class SudokuEngine {

    public static final int GRID_SIZE = 9;
    public static final int BOX_SIZE = 3;

    public static int[][] copyGrid(int[][] grid) {
        int[][] copy = new int[GRID_SIZE][GRID_SIZE];
        for (int row = 0; row < GRID_SIZE; row++) {
            System.arraycopy(grid[row], 0, copy[row], 0, GRID_SIZE);
        }
        return copy;
    }

    public static boolean isValidInitialGrid(int[][] grid) {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int value = grid[row][col];
                if (value == 0) {
                    continue;
                }

                grid[row][col] = 0;
                if (!isValidPlacement(grid, row, col, value)) {
                    grid[row][col] = value;
                    return false;
                }
                grid[row][col] = value;
            }
        }
        return true;
    }

    public static boolean solve(int[][] grid) {
        int[] emptyCell = findEmptyCell(grid);
        if (emptyCell == null) {
            return true;
        }

        int row = emptyCell[0];
        int col = emptyCell[1];

        for (int num = 1; num <= GRID_SIZE; num++) {
            if (isValidPlacement(grid, row, col, num)) {
                grid[row][col] = num;

                if (solve(grid)) {
                    return true;
                }

                grid[row][col] = 0;
            }
        }

        return false;
    }

    private static int[] findEmptyCell(int[][] grid) {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                if (grid[row][col] == 0) {
                    return new int[] { row, col };
                }
            }
        }
        return null;
    }

    public static boolean isValidPlacement(int[][] grid, int row, int col, int num) {
        for (int i = 0; i < GRID_SIZE; i++) {
            if (grid[row][i] == num || grid[i][col] == num) {
                return false;
            }
        }

        int boxRow = (row / BOX_SIZE) * BOX_SIZE;
        int boxCol = (col / BOX_SIZE) * BOX_SIZE;

        for (int r = boxRow; r < boxRow + BOX_SIZE; r++) {
            for (int c = boxCol; c < boxCol + BOX_SIZE; c++) {
                if (grid[r][c] == num) {
                    return false;
                }
            }
        }

        return true;
    }
}
