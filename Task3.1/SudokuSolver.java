import java.util.Scanner;

/**
 * Sudoku Solver CLI - takes an unsolved 9x9 grid and fills in missing numbers using backtracking.
 */
public class SudokuSolver {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Sudoku Solver ===");
        System.out.println("Enter the puzzle as 9 rows of 9 numbers.");
        System.out.println("Use 0 for empty cells. Separate values with spaces.\n");

        int[][] grid = readGrid(scanner);
        scanner.close();

        if (!SudokuEngine.isValidInitialGrid(grid)) {
            System.out.println("Invalid puzzle: the given numbers conflict with Sudoku rules.");
            return;
        }

        printGrid(grid, "Unsolved Puzzle");

        if (SudokuEngine.solve(grid)) {
            System.out.println();
            printGrid(grid, "Solved Puzzle");
        } else {
            System.out.println("\nNo solution exists for this puzzle.");
        }
    }

    private static int[][] readGrid(Scanner scanner) {
        int[][] grid = new int[SudokuEngine.GRID_SIZE][SudokuEngine.GRID_SIZE];

        for (int row = 0; row < SudokuEngine.GRID_SIZE; row++) {
            while (true) {
                System.out.printf("Row %d: ", row + 1);

                if (!scanner.hasNextLine()) {
                    return grid;
                }

                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("Please enter 9 numbers for this row.");
                    continue;
                }

                String[] parts = line.split("\\s+");
                if (parts.length != SudokuEngine.GRID_SIZE) {
                    System.out.println("Each row must contain exactly 9 numbers.");
                    continue;
                }

                boolean validRow = true;
                for (int col = 0; col < SudokuEngine.GRID_SIZE; col++) {
                    try {
                        int value = Integer.parseInt(parts[col]);
                        if (value < 0 || value > 9) {
                            System.out.println("Each value must be between 0 and 9.");
                            validRow = false;
                            break;
                        }
                        grid[row][col] = value;
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter valid integers only.");
                        validRow = false;
                        break;
                    }
                }

                if (validRow) {
                    break;
                }
            }
        }

        return grid;
    }

    private static void printGrid(int[][] grid, String title) {
        System.out.println(title + ":");
        System.out.println("+-------------------------+");

        for (int row = 0; row < SudokuEngine.GRID_SIZE; row++) {
            System.out.print("| ");
            for (int col = 0; col < SudokuEngine.GRID_SIZE; col++) {
                if (grid[row][col] == 0) {
                    System.out.print(". ");
                } else {
                    System.out.print(grid[row][col] + " ");
                }

                if ((col + 1) % SudokuEngine.BOX_SIZE == 0) {
                    System.out.print("| ");
                }
            }
            System.out.println();

            if ((row + 1) % SudokuEngine.BOX_SIZE == 0) {
                System.out.println("+-------------------------+");
            }
        }
    }
}
