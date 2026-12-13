package piece;

import main.GamePanel;
import main.Type;

public class Queen extends Piece {

	public Queen(int color, int col, int row) {
		super(color, col, row);
		
		// Set piece type
		type = Type.QUEEN;
		
		// Load the appropriate queen image based on color
		if (color == GamePanel.WHITE) {
			image = getImage("/piece/w-queen");
		}
		else {
			image = getImage("/piece/b-queen");
		}
	}
	
	// A queen attacks the same squares it can move to
	public boolean canAttack(int col, int row) {
	    return canMove(col, row); 
	}
	
	// Check whether the queen can move to the target square
	public boolean canMove(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

		if (isWithinBoard(targetCol, targetRow) &&
			!isSameSquare(targetCol, targetRow)) {
			
			// Vertical or horizontal movement (rook-like movement)
			if (targetCol == preCol || targetRow == preRow) {

				// The target square must be valid and the path must be clear
				if (isValidSquare(targetCol, targetRow) &&
					pieceIsOnStraightLine(targetCol, targetRow) == false) {
					return true;
				}
			}
			
			// Diagonal movement (bishop-like movement)
			if (Math.abs(targetCol - preCol) ==
				Math.abs(targetRow - preRow)) {
				
				// The target square must be valid and the path must be clear
				if (isValidSquare(targetCol, targetRow) &&
					pieceIsOnDiagonalLine(targetCol, targetRow) == false) {
					return true;
				}
			}
		}
		
		return false;
	}
}