package piece;

import main.GamePanel;
import main.Type;

public class Knight extends Piece {

	public Knight(int color, int col, int row) {
		super(color, col, row);
		
		// Set piece type
		type = Type.KNIGHT;
		
		// Load the appropriate knight image based on color
		if (color == GamePanel.WHITE) {
			image = getImage("/piece/w-knight");
		}
		else {
			image = getImage("/piece/b-knight");
		}
	}
	
	// A knight attacks the same squares it can move to
	public boolean canAttack(int col, int row) {
	    return canMove(col, row); 
	}
	
	// Check whether the knight can move to the target square
	public boolean canMove(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

		if (isWithinBoard(targetCol, targetRow)) {
			
			// A knight moves in an L-shape:
			// two squares in one direction and one square perpendicular
			if (Math.abs(targetCol - preCol) * Math.abs(targetRow - preRow) == 2) {
				
				// The target square must be empty or occupied by an opponent's piece
				if (isValidSquare(targetCol, targetRow)) {
					return true;
				}
			}
		}
		
		return false;
	}
}