const GRID_SIZE = 9;
const BOX_SIZE = 3;

const SAMPLE_PUZZLE = [
  [5, 3, 0, 0, 7, 0, 0, 0, 0],
  [6, 0, 0, 1, 9, 5, 0, 0, 0],
  [0, 9, 8, 0, 0, 0, 0, 6, 0],
  [8, 0, 0, 0, 6, 0, 0, 0, 3],
  [4, 0, 0, 8, 0, 3, 0, 0, 1],
  [7, 0, 0, 0, 2, 0, 0, 0, 6],
  [0, 6, 0, 0, 0, 0, 2, 8, 0],
  [0, 0, 0, 4, 1, 9, 0, 0, 5],
  [0, 0, 0, 0, 8, 0, 0, 7, 9],
];

const gridElement = document.getElementById("grid");
const statusElement = document.getElementById("status");
const solveBtn = document.getElementById("solveBtn");
const sampleBtn = document.getElementById("sampleBtn");
const clearBtn = document.getElementById("clearBtn");
const resetBtn = document.getElementById("resetBtn");

let initialGrid = createEmptyGrid();
let currentGrid = createEmptyGrid();

buildGrid();
loadSamplePuzzle();

solveBtn.addEventListener("click", solvePuzzle);
sampleBtn.addEventListener("click", loadSamplePuzzle);
clearBtn.addEventListener("click", clearGrid);
resetBtn.addEventListener("click", resetGrid);

function createEmptyGrid() {
  return Array.from({ length: GRID_SIZE }, () => Array(GRID_SIZE).fill(0));
}

function buildGrid() {
  gridElement.innerHTML = "";

  for (let row = 0; row < GRID_SIZE; row++) {
    for (let col = 0; col < GRID_SIZE; col++) {
      const input = document.createElement("input");
      input.type = "text";
      input.inputMode = "numeric";
      input.maxLength = 1;
      input.className = "cell";
      input.dataset.row = String(row);
      input.dataset.col = String(col);
      input.setAttribute("aria-label", `Row ${row + 1}, column ${col + 1}`);

      input.addEventListener("input", handleCellInput);
      input.addEventListener("keydown", handleCellKeydown);
      input.addEventListener("focus", () => input.select());

      gridElement.appendChild(input);
    }
  }
}

function handleCellInput(event) {
  const input = event.target;
  const row = Number(input.dataset.row);
  const col = Number(input.dataset.col);
  const value = input.value.replace(/[^1-9]/g, "");

  input.value = value;
  input.classList.remove("invalid");

  currentGrid[row][col] = value ? Number(value) : 0;
  updateCellStyles();
}

function handleCellKeydown(event) {
  const row = Number(event.target.dataset.row);
  const col = Number(event.target.dataset.col);

  if (event.key === "Backspace" || event.key === "Delete") {
    event.target.value = "";
    currentGrid[row][col] = 0;
    event.target.classList.remove("invalid");
    updateCellStyles();
    return;
  }

  const moves = {
    ArrowUp: [row - 1, col],
    ArrowDown: [row + 1, col],
    ArrowLeft: [row, col - 1],
    ArrowRight: [row, col + 1],
  };

  if (event.key in moves) {
    event.preventDefault();
    focusCell(...moves[event.key]);
  }
}

function focusCell(row, col) {
  if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
    return;
  }

  const index = row * GRID_SIZE + col;
  gridElement.children[index].focus();
}

function getInputs() {
  return Array.from(gridElement.querySelectorAll(".cell"));
}

function readGridFromInputs() {
  const grid = createEmptyGrid();
  getInputs().forEach((input) => {
    const row = Number(input.dataset.row);
    const col = Number(input.dataset.col);
    grid[row][col] = input.value ? Number(input.value) : 0;
  });
  return grid;
}

function renderGrid(grid, originalGrid) {
  getInputs().forEach((input) => {
    const row = Number(input.dataset.row);
    const col = Number(input.dataset.col);
    const value = grid[row][col];
    const wasGiven = originalGrid[row][col] !== 0;

    input.value = value === 0 ? "" : String(value);
    input.readOnly = false;
    input.classList.remove("given", "solved", "invalid");

    if (wasGiven && value !== 0) {
      input.classList.add("given");
      input.readOnly = true;
    } else if (!wasGiven && value !== 0) {
      input.classList.add("solved");
    }
  });
}

function updateCellStyles() {
  getInputs().forEach((input) => {
    const row = Number(input.dataset.row);
    const col = Number(input.dataset.col);
    const value = currentGrid[row][col];

    input.classList.remove("given", "solved");
    if (initialGrid[row][col] !== 0 && value !== 0) {
      input.classList.add("given");
      input.readOnly = true;
    } else {
      input.readOnly = false;
    }
  });
}

function setStatus(message, type = "") {
  statusElement.textContent = message;
  statusElement.className = `status${type ? ` ${type}` : ""}`;
}

function loadSamplePuzzle() {
  initialGrid = copyGrid(SAMPLE_PUZZLE);
  currentGrid = copyGrid(SAMPLE_PUZZLE);
  renderGrid(currentGrid, initialGrid);
  setStatus("Sample puzzle loaded. Click Solve Puzzle to continue.");
}

function clearGrid() {
  initialGrid = createEmptyGrid();
  currentGrid = createEmptyGrid();
  renderGrid(currentGrid, initialGrid);
  setStatus("Grid cleared.");
}

function resetGrid() {
  currentGrid = copyGrid(initialGrid);
  renderGrid(currentGrid, initialGrid);
  setStatus("Grid reset to the original puzzle.");
}

async function solvePuzzle() {
  currentGrid = readGridFromInputs();
  initialGrid = copyGrid(currentGrid);

  if (!isValidInitialGrid(copyGrid(currentGrid))) {
    setStatus("Invalid puzzle: some numbers conflict with Sudoku rules.", "error");
    return;
  }

  setStatus("Solving puzzle...");
  solveBtn.disabled = true;

  try {
    const response = await fetch("/api/solve", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ grid: currentGrid }),
    });

    const data = await response.json();

    if (data.status === "success" && data.grid) {
      currentGrid = data.grid;
      renderGrid(currentGrid, initialGrid);
      setStatus(data.message, "success");
      return;
    }

    setStatus(data.message || "Unable to solve this puzzle.", "error");
  } catch (error) {
    const workingGrid = copyGrid(currentGrid);
    if (solveLocally(workingGrid)) {
      currentGrid = workingGrid;
      renderGrid(currentGrid, initialGrid);
      setStatus("Puzzle solved locally using the backtracking algorithm.", "success");
    } else {
      setStatus("Could not reach the Java server and no local solution was found.", "error");
    }
  } finally {
    solveBtn.disabled = false;
  }
}

function copyGrid(grid) {
  return grid.map((row) => [...row]);
}

function isValidInitialGrid(grid) {
  for (let row = 0; row < GRID_SIZE; row++) {
    for (let col = 0; col < GRID_SIZE; col++) {
      const value = grid[row][col];
      if (value === 0) {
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

function solveLocally(grid) {
  const emptyCell = findEmptyCell(grid);
  if (!emptyCell) {
    return true;
  }

  const [row, col] = emptyCell;
  for (let num = 1; num <= GRID_SIZE; num++) {
    if (isValidPlacement(grid, row, col, num)) {
      grid[row][col] = num;
      if (solveLocally(grid)) {
        return true;
      }
      grid[row][col] = 0;
    }
  }

  return false;
}

function findEmptyCell(grid) {
  for (let row = 0; row < GRID_SIZE; row++) {
    for (let col = 0; col < GRID_SIZE; col++) {
      if (grid[row][col] === 0) {
        return [row, col];
      }
    }
  }
  return null;
}

function isValidPlacement(grid, row, col, num) {
  for (let i = 0; i < GRID_SIZE; i++) {
    if (grid[row][i] === num || grid[i][col] === num) {
      return false;
    }
  }

  const boxRow = Math.floor(row / BOX_SIZE) * BOX_SIZE;
  const boxCol = Math.floor(col / BOX_SIZE) * BOX_SIZE;

  for (let r = boxRow; r < boxRow + BOX_SIZE; r++) {
    for (let c = boxCol; c < boxCol + BOX_SIZE; c++) {
      if (grid[r][c] === num) {
        return false;
      }
    }
  }

  return true;
}
