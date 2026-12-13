package piece;

import main.GamePanel;
import main.Type;

public class Pawn extends Piece {

	public Pawn(int color, int col, int row) {
		super(color, col, row);
		
		// Set piece type
		type = Type.PAWN;
		
		// Load the appropriate pawn image based on color
		if (color == GamePanel.WHITE) {
			image = getImage("/piece/w-pawn");
		}
		else {
			image = getImage("/piece/b-pawn");
		}
	}
	
	// Check whether the pawn can attack the target square
	public boolean canAttack(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

	    // White pawns move upward, black pawns move downward
	    int direction = (color == GamePanel.WHITE) ? -1 : 1;
	    
	    // Pawns attack one square diagonally forward
	    int colDiff = Math.abs(targetCol - col);
	    int rowDiff = targetRow - row;
	    
	    return colDiff == 1 && rowDiff == direction;
	}
	
	// Check whether the pawn can move to the target square
	public boolean canMove(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

		if (isWithinBoard(targetCol, targetRow) && isSameSquare(targetCol, targetRow) == false) {
			
			// Determine movement direction based on pawn color
			int moveValue;
			if (color == GamePanel.WHITE) {
				moveValue = -1;
			}
			else {
				moveValue = 1;
			}
			
			// Get the piece on the target square, if any
			hittingP = getHittingP(targetCol, targetRow);
			
			// Move forward by one square
			if (targetCol == preCol &&
				targetRow == preRow + moveValue &&
				hittingP == null) {
				return true;
			}
			
			// Initial two-square move
			if (targetCol == preCol &&
				targetRow == preRow + moveValue * 2 &&
				hittingP == null &&
				moved == false &&
				pieceIsOnStraightLine(targetCol, targetRow) == false) {
				return true;
			}
			
			// Diagonal capture of an opponent's piece
			if (Math.abs(targetCol - preCol) == 1 &&
				targetRow == preRow + moveValue &&
				hittingP != null &&
				hittingP.color != color) {
				return true;
			}
			
			// En Passant capture
			if (Math.abs(targetCol - preCol) == 1 &&
				targetRow == preRow + moveValue) {

				for (Piece piece : GamePanel.simPieces) {

					// The adjacent pawn must have just moved two squares
					if (piece.col == targetCol &&
						piece.row == preRow &&
						piece.twoStepped == true) {

						hittingP = piece;
						return true;
					}
				}
			}
		}
		
		return false;
	}
}