package piece;

import main.GamePanel;
import main.Type;

public class Bishop extends Piece {

	public Bishop(int color, int col, int row) {
		super(color, col, row);
		
		// Set piece type
		type = Type.BISHOP;
		
		// Load the appropriate bishop image based on color
		if (color == GamePanel.WHITE) {
			image = getImage("/piece/w-bishop");
		}
		else {
			image = getImage("/piece/b-bishop");
		}
	}
	
	// A bishop attacks the same squares it can move to
	public boolean canAttack(int col, int row) {
	    return canMove(col, row); 
	}
	
	// Check whether the bishop can move to the target square
	public boolean canMove(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

		if (isWithinBoard(targetCol, targetRow) && isSameSquare(targetCol, targetRow) == false) {
			
			// A bishop moves diagonally
			if (Math.abs(targetCol - preCol) == Math.abs(targetRow - preRow)) {
				
				// The target square must be valid and the diagonal path must be clear
				if (isValidSquare(targetCol, targetRow) &&
					pieceIsOnDiagonalLine(targetCol, targetRow) == false) {
					return true;
				}
			}
		}
		
		return false;
	}
}