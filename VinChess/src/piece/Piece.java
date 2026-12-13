package piece;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.Board;
import main.GamePanel;
import main.Type;

public abstract class Piece {
	
	// Piece type (King, Queen, Rook, etc.)
	public Type type;

	// Piece image
	public BufferedImage image;

	// Pixel coordinates on the board
	public int x, y;

	// Current board position
	public int col, row;

	// Previous board position
	public int preCol, preRow;

	// Piece color (WHITE or BLACK)
	public int color;

	// Reference to a piece that can be captured
	public Piece hittingP;

	// Movement state flags
	public boolean moved, twoStepped;

	// Determines whether this piece can attack a target square
	public abstract boolean canAttack(int col, int row);
	
	
	public Piece(int color, int col, int row) {

		this.color = color;
		this.col = col;
		this.row = row;

		// Initialize pixel coordinates
		x = getX(col);
		y = getY(row);

		// Store initial position
		preCol = col;
		preRow = row;
	}
	
	// Load a piece image from resources
	public BufferedImage getImage(String imagePath) {
		
		BufferedImage image = null;
		
		try {
			image = ImageIO.read(getClass().getResourceAsStream(imagePath + ".png"));
			
		} catch (IOException e) {
			e.printStackTrace();
		}
		return image;
	}
	
	// Convert board column to pixel X coordinate
	public int getX(int col) {
		return col * Board.SQUARE_SIZE;
	}
	
	// Convert board row to pixel Y coordinate
	public int getY(int row) {
		return row * Board.SQUARE_SIZE;
	}
	
	// Convert pixel X coordinate to board column
	public int getCol(int x) {
		return (x + Board.HALF_SQUARE_SIZE)/Board.SQUARE_SIZE;
	}
	
	// Convert pixel Y coordinate to board row
	public int getRow(int y) {
		return (y + Board.HALF_SQUARE_SIZE)/Board.SQUARE_SIZE;
	}
	
	// Get the index of this piece in the simulation list
	public int getIndex() {
		for (int index = 0; index < GamePanel.simPieces.size(); index++) {
			if (GamePanel.simPieces.get(index) == this) {
				return index;
			}
		}
		return -1;
	}
	
	// Update piece position after a valid move
	public void updatePosition() {
		
		// Check whether a pawn moved two squares (for En Passant)
		if(type == Type.PAWN) {
			if(Math.abs(row - preRow) == 2) {
				twoStepped = true;
			}
		}

		// Update pixel coordinates
		x = getX(col);
		y = getY(row);

		// Save new position as previous position
		preCol = getCol(x);
		preRow = getRow(y);

		// Mark piece as moved
		moved = true;
	}
	
	// Restore piece to its previous position
	public void resetPosition() {
		col = preCol;
		row = preRow;
		x = getX(col);
		y = getY(row);
	}
	
	// Determines whether the piece can move to a target square
	public abstract boolean canMove(int targetCol, int targetRow);
	
	// Check if a square is inside the chessboard
	public boolean isWithinBoard(int targetCol, int targetRow) {
		if (targetCol >= 0 && targetCol <= 7 && targetRow >= 0 && targetRow <= 7) {
			return true;
		}
		return false;
	}
	
	// Check if the target square is the current square
	public boolean isSameSquare(int targetCol, int targetRow) {
		if (targetCol == preCol && targetRow == preRow) {
			return true;
		}
		return false;
	}
	
	// Get the piece occupying the target square
	public Piece getHittingP(int targetCol, int targetRow) {
		for (Piece piece : GamePanel.simPieces) {
			if (piece.col == targetCol && piece.row == targetRow && piece != this) {
				return piece;
			}
		}
		return null;
	}
	
	// Check whether the target square is available for movement
	public boolean isValidSquare(int targetCol, int targetRow) {
		
		hittingP = getHittingP(targetCol, targetRow);
		
		if (hittingP == null) { // Empty square
			return true;
		}
		else { // Occupied square
			if (hittingP.color != this.color) { // Enemy piece can be captured
				return true;
			} 
			else { // Friendly piece blocks the move
				hittingP = null;
			}
		}
		
		return false;
	}
	
	// Check whether a piece blocks a horizontal or vertical path
	public boolean pieceIsOnStraightLine(int targetCol, int targetRow) {
	    
	    // Moving left
	    for (int c = preCol - 1; c > targetCol; c--) {
	        for (Piece piece : GamePanel.simPieces) {
	            if (piece.col == c && piece.row == targetRow) {
	                return true;
	            }
	        }
	    }
	    
	    // Moving right
	    for (int c = preCol + 1; c < targetCol; c++) {
	        for (Piece piece : GamePanel.simPieces) {
	            if (piece.col == c && piece.row == targetRow) {
	                return true;
	            }
	        }
	    }
	    
	    // Moving up
	    for (int r = preRow - 1; r > targetRow; r--) {
	        for (Piece piece : GamePanel.simPieces) {
	            if (piece.col == targetCol && piece.row == r) {
	                return true;
	            }
	        }
	    }
	    
	    // Moving down
	    for (int r = preRow + 1; r < targetRow; r++) {
	        for (Piece piece : GamePanel.simPieces) {
	            if (piece.col == targetCol && piece.row == r) {
	                return true;
	            }
	        }
	    }
	    
	    return false; // Path is clear
	}
	
	// Check whether a piece blocks a diagonal path
	public boolean pieceIsOnDiagonalLine(int targetCol, int targetRow) {
    
    if (targetRow < preRow) {

        // Up-left diagonal
        for (int c = preCol - 1; c > targetCol; c--) {
            int diff = Math.abs(c - preCol);
            for (Piece piece : GamePanel.simPieces) {
                if (piece.col == c && piece.row == preRow - diff) {
                    return true;
                }
            }
        }
        
        // Up-right diagonal
        for (int c = preCol + 1; c < targetCol; c++) {
            int diff = Math.abs(c - preCol);
            for (Piece piece : GamePanel.simPieces) {
                if (piece.col == c && piece.row == preRow - diff) {
                    return true;
                }
            }
        }
    }
    
    if (targetRow > preRow) {

        // Down-left diagonal
        for (int c = preCol - 1; c > targetCol; c--) {
            int diff = Math.abs(c - preCol);
            for (Piece piece : GamePanel.simPieces) {
                if (piece.col == c && piece.row == preRow + diff) {
                    return true;
                }
            }
        }
        
        // Down-right diagonal
        for (int c = preCol + 1; c < targetCol; c++) {
            int diff = Math.abs(c - preCol);
            for (Piece piece : GamePanel.simPieces) {
                if (piece.col == c && piece.row == preRow + diff) {
                    return true;
                }
            }
        }
    }
    
    return false;
}
	
	// Update position after an undo operation
	public void updatePositionUndo() {
	    x = getX(col);
	    y = getY(row);
	    preCol = col;
	    preRow = row;

	    // Do not change the moved flag when undoing a move
	}
	
	// Draw the piece on the board
	public void draw(Graphics2D g2) {
		g2.drawImage(image, x, y, Board.SQUARE_SIZE, Board.SQUARE_SIZE, null);
	}
}