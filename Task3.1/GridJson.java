/**
 * Minimal JSON helpers for 9x9 Sudoku grids.
 */
public class GridJson {

    public static int[][] parseGrid(String json) {
        int[][] grid = new int[SudokuEngine.GRID_SIZE][SudokuEngine.GRID_SIZE];
        int row = 0;
        int col = 0;
        int i = 0;

        while (i < json.length() && row < SudokuEngine.GRID_SIZE) {
            char ch = json.charAt(i);

            if (Character.isDigit(ch) || ch == '-') {
                int start = i;
                if (ch == '-') {
                    i++;
                }
                while (i < json.length() && Character.isDigit(json.charAt(i))) {
                    i++;
                }
                grid[row][col] = Integer.parseInt(json.substring(start, i));
                col++;
                if (col == SudokuEngine.GRID_SIZE) {
                    col = 0;
                    row++;
                }
                continue;
            }

            i++;
        }

        return grid;
    }

    public static String gridToJson(int[][] grid) {
        StringBuilder json = new StringBuilder("[");
        for (int row = 0; row < SudokuEngine.GRID_SIZE; row++) {
            json.append("[");
            for (int col = 0; col < SudokuEngine.GRID_SIZE; col++) {
                json.append(grid[row][col]);
                if (col < SudokuEngine.GRID_SIZE - 1) {
                    json.append(",");
                }
            }
            json.append("]");
            if (row < SudokuEngine.GRID_SIZE - 1) {
                json.append(",");
            }
        }
        json.append("]");
        return json.toString();
    }

    public static String response(String status, String message, int[][] grid) {
        StringBuilder json = new StringBuilder();
        json.append("{\"status\":\"").append(status).append("\",");
        json.append("\"message\":\"").append(escape(message)).append("\",");
        json.append("\"grid\":").append(grid == null ? "null" : gridToJson(grid)).append("}");
        return json.toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
