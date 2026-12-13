# VinChess

A two-player, same-computer chess game written in Java (Swing).

## Features

- Drag-and-drop pieces with the mouse; only legal moves are allowed
- Special rules: castling, en passant, pawn promotion
- Detects check, checkmate, stalemate and draws by insufficient material
- Move history panel in algebraic notation
- Captured-piece counts for each side
- Undo the last move and reset the game
- Sound effects for moves, captures, check, promotion and game over

## Requirements

- JDK 8 or later

## Running the game

Run the precompiled build in the `bin` folder:

```bash
java -cp VinChess/bin main.Main
```

Or compile from source:

```bash
javac -d out $(find VinChess/src -name "*.java")
```

```bash
java -cp "out:VinChess/res" main.Main
```

On Windows, use `;` instead of `:` in the classpath (`out;VinChess/res`).

You can also open the `VinChess` folder in Eclipse or IntelliJ, mark `src` as the source folder and `res` as the resources folder, then run `main.Main`.

## How to play

- White moves first. Press and hold on a piece, drag it to the target square, then release.
- When a pawn reaches the last rank, choose the piece to promote it to.
- The **Undo** button (the icon next to Reset, bottom right) takes back the last move.
- The **Reset** button starts a new game.

## Project structure

```
VinChess/
├── src/
│   ├── main/
│   │   ├── Main.java       # Entry point, creates the game window
│   │   ├── GamePanel.java  # Game loop, rules and UI
│   │   ├── Board.java      # Draws the board
│   │   ├── Move.java       # Stores a move (used for undo)
│   │   ├── Mouse.java      # Mouse input handling
│   │   ├── Sound.java      # Sound effects
│   │   └── Type.java       # Piece type enum
│   └── piece/              # Piece classes: King, Queen, Rook, Bishop, Knight, Pawn
├── res/                    # Piece images, undo icon and sounds
└── bin/                    # Compiled build
```
