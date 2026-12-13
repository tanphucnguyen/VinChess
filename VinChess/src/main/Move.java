package main;

import piece.Piece;

public class Move {

	// Move notation in algebraic chess format
	public String algebraic;

	// Original position of the moved piece
	int oldCol, oldRow;

	// Destination position of the moved piece
	int newCol, newRow;

	// Piece that performed the move
	Piece pieceMoved;

	// Captured piece, if any
	Piece pieceCaptured;
    
	// Store important piece states for undo functionality
	// (e.g., first move status and two-square pawn move status)
	boolean pieceMovedStatus;
	boolean isTwoStepped;
    
	// Castling information
	Piece rookMoved;
	boolean rookMovedStatus;

	// Promotion information
	boolean isPromotion;
	Piece promotedPiece;

	// Indicates whether the move was an en passant capture
	boolean isEnPassant;

	public Move(Piece pieceMoved, int oldCol, int oldRow,
	            int newCol, int newRow, Piece pieceCaptured) {

		this.pieceMoved = pieceMoved;
		this.oldCol = oldCol;
		this.oldRow = oldRow;
		this.newCol = newCol;
		this.newRow = newRow;
		this.pieceCaptured = pieceCaptured;
        
		// Save the piece state before the move
		// so it can be restored during undo
		this.pieceMovedStatus = pieceMoved.moved;
		this.isTwoStepped = pieceMoved.twoStepped;
	}
}