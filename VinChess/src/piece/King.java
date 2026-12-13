package piece;

import main.GamePanel;
import main.Type;

public class King extends Piece {

	public King(int color, int col, int row) {
		super(color, col, row);
		
		// Set piece type
		type = Type.KING;
		
		// Load the appropriate king image based on color
		if (color == GamePanel.WHITE) {
			image = getImage("/piece/w-king");
		}
		else {
			image = getImage("/piece/b-king");
		}
	}
	
	// A king attacks the same squares it can move to
	public boolean canAttack(int col, int row) {
	    return canMove(col, row); 
	}
	
	// Check whether the king can move to the target square
	public boolean canMove(int targetCol, int targetRow) {

		// Ensure current and target positions are within board boundaries
		if (col < 0 || col > 7 || row < 0 || row > 7) return false;

		if (targetCol < 0 || targetCol > 7 || targetRow < 0 || targetRow > 7) {
	        return false;
	    }

		if (isWithinBoard(targetCol, targetRow)) {
			
			// Normal king movement:
			// one square horizontally, vertically, or diagonally
			if (Math.abs(targetCol - preCol) + Math.abs(targetRow - preRow) == 1 ||
					Math.abs(targetCol - preCol) * Math.abs(targetRow - preRow) == 1) {
				
				if (isValidSquare(targetCol, targetRow)) {
					return true;
				}
			}
			
			// Check whether the king is currently in check
			boolean isInCheck = (color == GamePanel.WHITE) ? 
                    GamePanel.whiteInCheck : GamePanel.blackInCheck;
			
			// Castling is only possible if the king has not moved
			// and is not currently in check
			if (!moved && !isInCheck) {

			    // Kingside castling (right side)
				if (targetCol == preCol + 2 && targetRow == preRow) {

				    // Squares between king and rook must be empty
				    if (getHittingP(preCol + 1, preRow) == null
				        && getHittingP(preCol + 2, preRow) == null) {

				        for (Piece piece : GamePanel.simPieces) {

				            // Find the corresponding rook
				            if (piece.col == preCol + 3 && piece.row == preRow
				                    && piece.type == Type.ROOK
				                    && piece.color == color
				                    && !piece.moved) {

				                GamePanel.castlingP = piece;

				                // The king cannot move through or land on
				                // a square that is under attack
				                if (!GamePanel.isSquareAttacked(preCol + 1, preRow, color) &&
				                    !GamePanel.isSquareAttacked(preCol + 2, preRow, color)) {
				                        
				                        GamePanel.castlingP = piece;
				                        return true;
				                }
				            }
				        }
				    }
				}

			    // Queenside castling (left side)
				if (targetCol == preCol - 2 && targetRow == preRow) {

				    // Squares between king and rook must be empty
				    if (getHittingP(preCol - 1, preRow) == null &&
				        getHittingP(preCol - 2, preRow) == null &&
				        getHittingP(preCol - 3, preRow) == null) {

				        for (Piece piece : GamePanel.simPieces) {

				            // Find the corresponding rook
				            if (piece.col == preCol - 4 && piece.row == preRow
				                    && piece.type == Type.ROOK
				                    && piece.color == color
				                    && !piece.moved) {

				                GamePanel.castlingP = piece;

				                // The king cannot move through or land on
				                // a square that is under attack
				                if (!GamePanel.isSquareAttacked(preCol - 1, preRow, color) &&
				                    !GamePanel.isSquareAttacked(preCol - 2, preRow, color)) {

				                        GamePanel.castlingP = piece;
				                        return true;
				                }
				            }
				        }
				    }
				}
			}
		}
		
		return false;
	}
}