package main;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.JButton;

import piece.Bishop;
import piece.King;
import piece.Knight;
import piece.Pawn;
import piece.Piece;
import piece.Queen;
import piece.Rook;

import java.util.Stack;
import java.awt.image.BufferedImage;

@SuppressWarnings("serial")
public class GamePanel extends JPanel implements Runnable {
	
	// Window dimensions
	public static final int WIDTH = 1100;
	public static final int HEIGHT = 800;

	// Target frames per second
	final int FPS = 60;

	// Main game thread
	Thread gameThread;

	// Game components
	Board board = new Board();
	Mouse mouse = new Mouse();
	
	// Undo button image and position
	private BufferedImage undoBtn;
	private final int undoBtnX = 820; // Position on the right-side control panel
	private final int undoBtnY = 740; 
	private final int undoBtnSize = 40; // Square image size
	
	// Move history display
	private javax.swing.JTextArea moveHistoryArea;
	private javax.swing.JScrollPane moveHistoryScroll;
	private java.util.List<String> moveHistoryStrings = new java.util.ArrayList<>();
	
	// Piece collections
	public static ArrayList<Piece> pieces = new ArrayList<>();
	public static ArrayList<Piece> simPieces = new ArrayList<>();
	ArrayList<Piece> promoPieces = new ArrayList<>();

	// Currently selected piece and checking piece
	Piece activeP, checkingP;

	// Rook involved in castling
	public static Piece castlingP;

	// Stores captured piece during move simulation
	Piece savedHittingP; // Changes by Qminh
	
	// Player colors
	public static final int WHITE = 0;
	public static final int BLACK = 1;

	// Current player's turn
	int currentColor = WHITE;
	
	// Game state flags
	boolean canMove;
	boolean validSquare;
	boolean promotion;
	boolean gameover;
	boolean stalemate;

	// Check status flags
	public static boolean whiteInCheck;
	public static boolean blackInCheck;
	
	// Track captured pieces for both sides
	public static Map<Type, Integer> capturedWhiteCounts = new HashMap<>();
	public static Map<Type, Integer> capturedBlackCounts = new HashMap<>();
	
	// Undo move history stack
	Stack<Move> moveHistory = new Stack<>();

	// Last move used for move highlighting
	Move lastMoveTrace = null; // Changes made by Qminh
	
	// Reset game button
	private JButton resetButton;
	
	// Sound manager
	Sound sound = new Sound();

	// Play a sound effect by index
	public void playSE(int i) {
	    sound.setFile(i);
	    sound.play();
	}
	
	// Constructor
	public GamePanel() {

		// Set panel size and background color
		setPreferredSize(new Dimension(WIDTH, HEIGHT));
		setBackground(new Color(38, 37, 34));

		// Register mouse listeners
		addMouseMotionListener(mouse);
		addMouseListener(mouse);
		
		// Enable absolute positioning for UI components
		setLayout(null);

	    // Create reset button
	    resetButton = new JButton("Reset");
	    
	    // Create move history text area
	    moveHistoryArea = new javax.swing.JTextArea();
	    moveHistoryArea.setEditable(false);
	    moveHistoryArea.setBackground(Color.BLACK);
	    moveHistoryArea.setForeground(Color.WHITE);

	    // Remove the blinking text cursor completely
	    moveHistoryArea.setCaret(new javax.swing.text.DefaultCaret() {
	        @Override
	        public void paint(Graphics g) {
	            // Empty implementation to hide caret rendering
	        }
	    });
	    
	    // Create scroll pane for move history
        moveHistoryScroll = new javax.swing.JScrollPane(moveHistoryArea);
        moveHistoryScroll.setBounds(800, 240, 280, 260); // x, y, width, height
        
        // Always show vertical scrollbar when needed
        moveHistoryScroll.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Show horizontal scrollbar only when necessary
        moveHistoryScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        // Dark theme color for move history panel
        Color darkBoxColor = new Color(70, 68, 65);
        
        // Add white border around scroll pane
        moveHistoryScroll.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 1));
        
        // Match background colors across all scroll pane layers
        moveHistoryScroll.setBackground(darkBoxColor);
        moveHistoryScroll.getViewport().setBackground(darkBoxColor);
        
        // Match scrollbar backgrounds with panel theme
        moveHistoryScroll.getVerticalScrollBar().setBackground(darkBoxColor);
        moveHistoryScroll.getHorizontalScrollBar().setBackground(darkBoxColor);
        
        // Configure text area appearance
        moveHistoryArea.setBackground(darkBoxColor);
        moveHistoryArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        
        // Add move history panel to game panel
        this.add(moveHistoryScroll);
	    
	    // Set reset button position and size
	    resetButton.setBounds(890, 740, 120, 40);
	    resetButton.setFocusable(false);
	    
	    // Reset button action handler
	    resetButton.addActionListener(e -> {

	        // If game has ended, ask player to start a new game
	        if (gameover || stalemate) {

	            int response = javax.swing.JOptionPane.showConfirmDialog(
	                    this, "Do you want to play again?", "New Game",
	                    javax.swing.JOptionPane.YES_NO_OPTION);

	            if (response == javax.swing.JOptionPane.YES_OPTION) {
	                resetGame();
	            }

	        } else {

	            // Confirm reset during an ongoing game
	            int response = javax.swing.JOptionPane.showConfirmDialog(
	                    this, "Are you sure you want to reset?", "Reset",
	                    javax.swing.JOptionPane.YES_NO_OPTION);

	            if (response == javax.swing.JOptionPane.YES_OPTION) {
	                resetGame();
	            }
	        }
	    });

	    // Add reset button to panel
	    this.add(resetButton);
		
		// Initialize chess pieces
		setPieces();

		// Copy pieces to simulation list
		copyPieces(pieces, simPieces);

		// Check initial king safety
		whiteInCheck = isKingInCheck(WHITE);
		blackInCheck = isKingInCheck(BLACK);
		
		try {

	        // Load undo button image from resources
			undoBtn = javax.imageio.ImageIO.read(
					getClass().getResourceAsStream("/undo/undo.png"));

	    } catch (Exception e) {
	    	e.printStackTrace();
	    }

		// Play background/startup sound
		playSE(5);
	}
	
	// Start the game thread
	public void launchGame() {
		gameThread = new Thread(this);
		gameThread.start();
	}

	// Initialize all chess pieces on the board
	public void setPieces() {
		
		// WHITE team
		pieces.add(new Pawn(WHITE, 0, 6));
		pieces.add(new Pawn(WHITE, 1, 6));
		pieces.add(new Pawn(WHITE, 2, 6));
		pieces.add(new Pawn(WHITE, 3, 6));
		pieces.add(new Pawn(WHITE, 4, 6));
		pieces.add(new Pawn(WHITE, 5, 6));
		pieces.add(new Pawn(WHITE, 6, 6));
		pieces.add(new Pawn(WHITE, 7, 6));

		// White major and minor pieces
		pieces.add(new Rook(WHITE, 0, 7));
		pieces.add(new Rook(WHITE, 7, 7));
		pieces.add(new Knight(WHITE, 1, 7));
		pieces.add(new Knight(WHITE, 6, 7));
		pieces.add(new Bishop(WHITE, 2, 7));
		pieces.add(new Bishop(WHITE, 5, 7));
		pieces.add(new Queen(WHITE, 3, 7));
		pieces.add(new King(WHITE, 4, 7));
		
		// BLACK team
		pieces.add(new Pawn(BLACK, 0, 1));
		pieces.add(new Pawn(BLACK, 1, 1));
		pieces.add(new Pawn(BLACK, 2, 1));
		pieces.add(new Pawn(BLACK, 3, 1));
		pieces.add(new Pawn(BLACK, 4, 1));
		pieces.add(new Pawn(BLACK, 5, 1));
		pieces.add(new Pawn(BLACK, 6, 1));
		pieces.add(new Pawn(BLACK, 7, 1));

		// Black major and minor pieces
		pieces.add(new Rook(BLACK, 0, 0));
		pieces.add(new Rook(BLACK, 7, 0));
		pieces.add(new Knight(BLACK, 1, 0));
		pieces.add(new Knight(BLACK, 6, 0));
		pieces.add(new Bishop(BLACK, 2, 0));
		pieces.add(new Bishop(BLACK, 5, 0));
		pieces.add(new Queen(BLACK, 3, 0));
		pieces.add(new King(BLACK, 4, 0));
	}

	// Copy all pieces from one list to another
	private void copyPieces(ArrayList<Piece> source, ArrayList<Piece> target) {
		
		target.clear();

		for (int i = 0; i < source.size(); i++) {
			target.add(source.get(i));
		}
	}

	@Override
	public void run() {
		
		// Main game loop
		double drawInterval = 1000000000 / FPS;
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;
		
		while (gameThread != null) {
			
			currentTime = System.nanoTime();
			
			// Calculate elapsed time and accumulate updates
			delta += (currentTime - lastTime) / drawInterval;
			lastTime = currentTime;
			
			// Update game state and redraw when enough time has passed
			if (delta >= 1) {
				update();
				repaint();
				delta--;
			}
		}
	}
	
	private void update() {

		// Show or hide the move history panel during pawn promotion
		if (moveHistoryScroll != null) {

			// Hide history while promotion options are displayed
		    moveHistoryScroll.setVisible(!promotion);
		}
		
		// Handle pawn promotion state
		if(promotion) {
			promoting();
		}
		else if(gameover == false && stalemate == false){

			// Check if the undo button is clicked
	        if (mouse.pressed && activeP == null) {

	            if (mouse.x >= undoBtnX && mouse.x <= undoBtnX + undoBtnSize &&
	                mouse.y >= undoBtnY && mouse.y <= undoBtnY + undoBtnSize) {
	                
	                undo();
	                mouse.pressed = false;
	                return;
	            }
	        }

			///// MOUSE BUTTON PRESSED /////
			if (mouse.pressed) {

				if (activeP == null) {
					
					// No piece selected yet, try selecting one
					for (Piece piece : simPieces) {
						
						// Select an allied piece under the mouse cursor
						if (piece.color == currentColor &&
								piece.col == mouse.x/Board.SQUARE_SIZE &&
								piece.row == mouse.y/Board.SQUARE_SIZE) {
							
							activeP = piece;
						}
					}
				}
				else {

					// Simulate movement while dragging a piece
					simulate();
				}
			}
			
			///// MOUSE BUTTON RELEASED /////
			if (mouse.pressed == false) {

				if (activeP != null) {
					
					// A piece was being dragged and has now been released
					if (validSquare) {
						
						// Create and store the move in history
						Move m = new Move(activeP, activeP.preCol, activeP.preRow,
								activeP.col, activeP.row, savedHittingP);

						// Detect en passant capture
					    if(activeP.type == Type.PAWN &&
					       activeP.col != activeP.preCol &&
					       activeP.hittingP == null) {

					        m.isEnPassant = true;
					    }

					    // Store rook information if castling occurred
					    if (castlingP != null) {
					        m.rookMoved = castlingP;
					        m.rookMovedStatus = castlingP.moved;
					    }

					    // Save move to undo stack
					    moveHistory.push(m);

					    // Generate algebraic notation
					    String algebraic = getAlgebraicNotation(m);

					    // Save move for board highlighting
					    lastMoveTrace = m;

					    // Determine whether this move captured a piece
					    boolean isCapture = (savedHittingP != null || m.isEnPassant);

					    savedHittingP = null;

					    // Check if opponent's king is in check
					    int opponent = (currentColor == WHITE) ? BLACK : WHITE;

					    if (isKingInCheck(opponent)) {
					        algebraic += "+";
					    }

					    // Save notation in history list
					    m.algebraic = algebraic;
					    moveHistoryStrings.add(algebraic);
					    updateHistoryDisplay();

					    // Update captured piece statistics
					    if (m.pieceCaptured != null &&
					        m.pieceCaptured.type != Type.KING) {

					        Piece captured = m.pieceCaptured;

					        Map<Type, Integer> targetMap =
					                (captured.color == WHITE)
					                ? capturedWhiteCounts
					                : capturedBlackCounts;

					        targetMap.put(
					                captured.type,
					                targetMap.getOrDefault(captured.type, 0) + 1);
					    }
						
						// Apply simulated board state to actual game state
						copyPieces(simPieces, pieces);

						// Update moved piece position
						activeP.updatePosition();

						// Update rook position if castling occurred
						if (castlingP != null) {
							castlingP.updatePosition();
						}
						
						// Refresh check status for both kings
						whiteInCheck = isKingInCheck(WHITE);
						blackInCheck = isKingInCheck(BLACK);
						
						// Check for endgame conditions
						if (isCheckmate(opponent)) {

						    gameover = true;
						    playSE(3);

						}
						else if (isStalemate(opponent) ||
								 isInsufficientMaterial()) {

						    stalemate = true;
						    playSE(4);

						}
						else if (isKingInCheck(opponent)) {

					        // Check sound
					        playSE(2);

					    }
					    else if (canPromote()) {

					    	// Promotion handled below

					    }
					    else if (isCapture) {

					        // Capture sound
					        playSE(1);

					    }
					    else {

					        // Normal move sound
					        playSE(0);
					    }

						// Enter promotion mode if applicable
						if(canPromote()) {

							promotion = true;

						}
						else {

							// Switch turn to the other player
							changePlayer();
						}
					}
					else {

						// Invalid move: restore original board state
						copyPieces(pieces, simPieces);

						// Return piece to its original square
						activeP.resetPosition();

						activeP = null;
						savedHittingP = null;
					}
				}
			}
		}
	}
	
	// Update the move history display panel
	private void updateHistoryDisplay() {

	    StringBuilder sb = new StringBuilder();
	    
	    // Set tab size for aligning Black's moves neatly
	    int tabSize = 17;
	    moveHistoryArea.setTabSize(tabSize);

	    int moveNum = 1;

	    // Display moves in pairs (White move - Black move)
	    for (int i = 0; i < moveHistoryStrings.size(); i += 2) {

	        String whiteMove = moveHistoryStrings.get(i);
	        String blackMove = (i + 1 < moveHistoryStrings.size())
	                ? moveHistoryStrings.get(i + 1)
	                : "";
	        
	        // Format move number (e.g., "1.", "10.")
	        String numStr = moveNum + ".";
	        
	        // Keep move numbers aligned regardless of digit count
	        sb.append(String.format("%-5s", numStr)).append(whiteMove);
	        
	        // Align Black's move using a tab character
	        if (!blackMove.isEmpty()) {
	            sb.append("\t").append(blackMove);
	        }
	        
	        sb.append("\n");
	        moveNum++;
	    }

	    // Update displayed move history
	    moveHistoryArea.setText(sb.toString());

	    // Automatically scroll to the latest move
	    moveHistoryArea.setCaretPosition(
	            moveHistoryArea.getDocument().getLength());
	}

	// Undo the most recent move
	public void undo() {

	    // No moves available to undo
	    if (moveHistory.isEmpty()) return;

	    // Retrieve the last move from history
	    Move lastMove = moveHistory.pop();

	    // Remove corresponding algebraic notation entry
	    if (!moveHistoryStrings.isEmpty()) {
	        moveHistoryStrings.remove(moveHistoryStrings.size() - 1);
	        updateHistoryDisplay();
	    }

	    Piece p = lastMove.pieceMoved;

	    // Restore the moved piece's original position and state
	    p.col = lastMove.oldCol;
	    p.row = lastMove.oldRow;
	    p.moved = lastMove.pieceMovedStatus;
	    p.twoStepped = lastMove.isTwoStepped;
	    p.updatePositionUndo();

	    // Restore captured piece if one existed
	    if (lastMove.pieceCaptured != null) {

	        Map<Type, Integer> map =
	                (lastMove.pieceCaptured.color == WHITE)
	                ? capturedWhiteCounts
	                : capturedBlackCounts;

	        int count =
	                map.getOrDefault(lastMove.pieceCaptured.type, 0);

	        // Update captured piece statistics
	        if (count <= 1) {
	            map.remove(lastMove.pieceCaptured.type);
	        } else {
	            map.put(lastMove.pieceCaptured.type, count - 1);
	        }

	        // Add captured piece back to the board
	        if (!pieces.contains(lastMove.pieceCaptured)) {
	            pieces.add(lastMove.pieceCaptured);
	        }
	    }

	    // Restore rook position if the move was castling
	    if (lastMove.rookMoved != null) {

	        Piece rook = lastMove.rookMoved;

	        // Return rook to its original square
	        rook.col = (lastMove.newCol == 2) ? 0 : 7;

	        // Restore rook's moved status
	        rook.moved = lastMove.rookMovedStatus;

	        rook.x = rook.getX(rook.col);
	        rook.preCol = rook.col;
	    }

	    // Undo pawn promotion if applicable
	    if (lastMove.isPromotion &&
	        lastMove.promotedPiece != null) {

	        pieces.remove(lastMove.promotedPiece);

	        if (!pieces.contains(p)) {
	            pieces.add(p);
	        }
	    }

	    // Synchronize simulation pieces with actual board state
	    copyPieces(pieces, simPieces);

	    // Return turn to the player who made the undone move
	    currentColor = (p.color == WHITE) ? WHITE : BLACK;

	    // Recalculate check status for both kings
	    whiteInCheck = isKingInCheck(WHITE);
	    blackInCheck = isKingInCheck(BLACK);

	    // Clear game-ending states
	    gameover = false;
	    stalemate = false;
	    activeP = null;

	    // Play appropriate sound effect
	    if (whiteInCheck || blackInCheck) {
	        playSE(2); // Check sound
	    } else {
	        playSE(0); // Normal move sound
	    }

	    // Update highlighted move trace
	    lastMoveTrace = moveHistory.isEmpty()
	            ? null
	            : moveHistory.peek();

	    repaint();
	}
	
	// Generate algebraic notation for a move
	private String getAlgebraicNotation(Move move) {

	    Piece p = move.pieceMoved;
	    Type type = p.type;

	    int oldCol = move.oldCol, oldRow = move.oldRow;
	    int newCol = move.newCol, newRow = move.newRow;

	    // Determine whether the move captures a piece
	    boolean isCapture =
	            (move.pieceCaptured != null || move.isEnPassant);

	    // Handle castling notation
	    if (type == Type.KING &&
	        Math.abs(newCol - oldCol) == 2) {

	        return (newCol == 6) ? "O-O" : "O-O-O";
	    }

	    // Get piece symbol and square names
	    String pieceSymbol = getPieceSymbol(type);
	    String fromSquare = getSquareName(oldCol, oldRow);
	    String toSquare = getSquareName(newCol, newRow);

	    String moveStr;

	    if (type == Type.PAWN) {

	        if (isCapture) {

	            // Pawn capture notation (e.g., exd5)
	            moveStr = fromSquare.charAt(0) + "x" + toSquare;

	        } else {

	            // Normal pawn move (e.g., e4)
	            moveStr = toSquare;
	        }

	    } else {

	        // Piece move notation (e.g., Nf3, Bxe6)
	        moveStr = pieceSymbol +
	                  (isCapture ? "x" : "") +
	                  toSquare;
	    }

	    // Check/checkmate symbols are added later
	    return moveStr;
	}

	// Return the standard algebraic symbol for a piece type
	private String getPieceSymbol(Type type) {

	    switch (type) {

	        case KING:   return "K";
	        case QUEEN:  return "Q";
	        case ROOK:   return "R";
	        case BISHOP: return "B";
	        case KNIGHT: return "N";

	        default:     return "";
	    }
	}

	// Convert board coordinates to chess square notation
	private String getSquareName(int col, int row) {

	    char file = (char) ('a' + col);
	    int rank = 8 - row; // Row 0 corresponds to rank 8

	    return "" + file + rank;
	}

	// Check whether the specified player has at least one legal move
	private boolean hasLegalMove(int color) {

	    for (Piece piece : simPieces) {

	        if (piece.color == color) {

	            for (int col = 0; col < 8; col++) {

	                for (int row = 0; row < 8; row++) {

	                    // Check whether the piece can move there
	                    if (piece.canMove(col, row)) {

	                        // Verify the move does not leave its king in check
	                        if (isLegalMove(piece, col, row)) {
	                            return true;
	                        }
	                    }
	                }
	            }
	        }
	    }

	    return false;
	}

	// Verify whether a move is legal by checking king safety
	private boolean isLegalMove(
	        Piece piece,
	        int targetCol,
	        int targetRow) {

	    int oldCol = piece.col;
	    int oldRow = piece.row;

	    Piece captured = piece.hittingP;

	    int capturedCol = -1;
	    int capturedRow = -1;

	    // Temporarily remove captured piece from the board
	    if (captured != null) {

	        capturedCol = captured.col;
	        capturedRow = captured.row;

	        captured.col = -1;
	        captured.row = -1;
	    }

	    // Simulate the move
	    piece.col = targetCol;
	    piece.row = targetRow;

	    // Move is legal if own king remains safe
	    boolean safe = !isKingInCheck(piece.color);

	    // Restore original board state
	    piece.col = oldCol;
	    piece.row = oldRow;

	    if (captured != null) {

	        captured.col = capturedCol;
	        captured.row = capturedRow;
	    }

	    return safe;
	}

	// Simulate piece movement while dragging with the mouse
	private void simulate() {

	    canMove = false;
	    validSquare = false;

	    // Restore simulation board before each update
	    copyPieces(pieces, simPieces);

	    activeP.hittingP = null;

	    // Reset castling rook position if necessary
	    if (castlingP != null) {

	        castlingP.col = castlingP.preCol;
	        castlingP.x = castlingP.getX(castlingP.col);

	        castlingP = null;
	    }

	    // Update dragged piece position based on mouse coordinates
	    activeP.x = mouse.x - Board.HALF_SQUARE_SIZE;
	    activeP.y = mouse.y - Board.HALF_SQUARE_SIZE;

	    activeP.col = activeP.getCol(activeP.x);
	    activeP.row = activeP.getRow(activeP.y);

	    // Check whether the destination square is reachable
	    if (activeP.canMove(activeP.col, activeP.row)) {

	        canMove = true;

	        // Temporarily remove captured piece from simulation
	        if (activeP.hittingP != null) {

	            simPieces.remove(activeP.hittingP.getIndex());
	        }

	        // Handle castling simulation
	        checkCastling();

	        // Ensure the move does not expose the king
	        if (!isKingInCheck(currentColor)) {

	            validSquare = true;

	            // Save captured piece before the next simulation cycle
	            savedHittingP = activeP.hittingP;
	        }
	    }
	}
	
	// Check whether the specified king is currently in check
	private boolean isKingInCheck(int color) {

	    // Find the king of the given color
	    Piece king = getKing(color);

	    // Check if any opponent piece can attack the king
	    for (Piece piece : simPieces) {

	        if (piece.color != color &&
	            piece.canMove(king.col, king.row)) {

	            // Store the attacking piece
	            checkingP = piece;
	            return true;
	        }
	    }

	    checkingP = null;
	    return false;
	}

	// Retrieve the king of the specified color
	private Piece getKing(int color) {

	    for (Piece piece : simPieces) {

	        if (piece.type == Type.KING &&
	            piece.color == color) {

	            return piece;
	        }
	    }

	    return null;
	}

	// Check whether the specified player is checkmated
	private boolean isCheckmate(int color) {

	    return isKingInCheck(color) &&
	           !hasLegalMove(color);
	}

	// Check whether the specified player is stalemated
	private boolean isStalemate(int color) {

	    return !isKingInCheck(color) &&
	           !hasLegalMove(color);
	}

	// Determine whether a piece is a minor piece
	private boolean isMinor(Piece piece) {

	    return piece.type == Type.BISHOP ||
	           piece.type == Type.KNIGHT;
	}

	// Check for insufficient material draw conditions
	private boolean isInsufficientMaterial() {

	    int whiteCount = 0;
	    int blackCount = 0;

	    Piece whitePiece = null;
	    Piece blackPiece = null;

	    // Count all non-king pieces remaining on the board
	    for (Piece piece : pieces) {

	        if (piece.type != Type.KING) {

	            if (piece.color == WHITE) {

	                whiteCount++;
	                whitePiece = piece;

	            } else {

	                blackCount++;
	                blackPiece = piece;
	            }
	        }
	    }

	    // King vs King
	    if (whiteCount == 0 && blackCount == 0) {
	        return true;
	    }

	    // King + one minor piece vs King
	    if (whiteCount == 1 &&
	        blackCount == 0 &&
	        isMinor(whitePiece)) {

	        return true;
	    }

	    if (blackCount == 1 &&
	        whiteCount == 0 &&
	        isMinor(blackPiece)) {

	        return true;
	    }

	    // King + Bishop vs King + Bishop
	    if (whiteCount == 1 && blackCount == 1) {

	        if (whitePiece.type == Type.BISHOP &&
	            blackPiece.type == Type.BISHOP) {

	            return true;
	        }
	    }

	    return false;
	}

	// Check whether a square is attacked by any opponent piece
	public static boolean isSquareAttacked(
	        int col,
	        int row,
	        int color) {

	    for (Piece piece : simPieces) {

	        // Only consider enemy pieces
	        if (piece.color != color) {

	            if (piece.canAttack(col, row)) {
	                return true;
	            }
	        }
	    }

	    return false;
	}

	// Update rook position during castling simulation
	private void checkCastling() {

	    if (castlingP != null) {

	        // Queenside castling
	        if (castlingP.col == 0) {

	            castlingP.col += 3;

	        }
	        // Kingside castling
	        else if (castlingP.col == 7) {

	            castlingP.col -= 2;
	        }

	        castlingP.x = castlingP.getX(castlingP.col);
	    }
	}

	// Switch turn to the opposing player
	private void changePlayer() {

	    if (currentColor == WHITE) {

	        currentColor = BLACK;

	        // Reset Black pawns' two-step status
	        for (Piece piece : pieces) {

	            if (piece.color == BLACK) {
	                piece.twoStepped = false;
	            }
	        }
	    }
	    else {

	        currentColor = WHITE;

	        // Reset White pawns' two-step status
	        for (Piece piece : pieces) {

	            if (piece.color == WHITE) {
	                piece.twoStepped = false;
	            }
	        }
	    }

	    // Clear selected piece
	    activeP = null;
	}
	
	// Check whether the selected pawn is eligible for promotion
	private boolean canPromote() {

		if(activeP.type == Type.PAWN) {

			// White pawn reaches rank 8 or Black pawn reaches rank 1
			if(currentColor == WHITE && activeP.row == 0 ||
			   currentColor == BLACK && activeP.row == 7) {

				// Create available promotion options
				promoPieces.clear();

				promoPieces.add(new Rook(currentColor, 9, 2));
				promoPieces.add(new Knight(currentColor, 9, 3));
				promoPieces.add(new Bishop(currentColor, 9, 4));
				promoPieces.add(new Queen(currentColor, 9, 5));

				return true;
			}
		}

		return false;
	}

	@SuppressWarnings("incomplete-switch")

	// Handle pawn promotion selection
	private void promoting() {

	    if (mouse.pressed) {

	        // Check whether a promotion piece has been selected
	        for (Piece piece : promoPieces) {

	            if (piece.col == mouse.x / Board.SQUARE_SIZE &&
	                piece.row == mouse.y / Board.SQUARE_SIZE) {

	                Piece newP = null;

	                // Create the promoted piece
	                switch (piece.type) {

	                    case ROOK:
	                        newP = new Rook(currentColor, activeP.col, activeP.row);
	                        break;

	                    case KNIGHT:
	                        newP = new Knight(currentColor, activeP.col, activeP.row);
	                        break;

	                    case QUEEN:
	                        newP = new Queen(currentColor, activeP.col, activeP.row);
	                        break;

	                    case BISHOP:
	                        newP = new Bishop(currentColor, activeP.col, activeP.row);
	                        break;
	                }

	                if (newP != null) {

	                    // Mark the last move as a promotion move
	                    if (!moveHistory.isEmpty()) {

	                        Move lastMove = moveHistory.peek();

	                        lastMove.isPromotion = true;
	                        lastMove.promotedPiece = newP;
	                    }

	                    // Add promoted piece to the board
	                    simPieces.add(newP);

	                    if (!moveHistory.isEmpty()) {

	                        Move lastMove = moveHistory.peek();

	                        lastMove.isPromotion = true;
	                        lastMove.promotedPiece = newP;

	                        // Update algebraic notation with promotion suffix
	                        String promoPiece = getPieceSymbol(newP.type);
	                        String oldAlg = lastMove.algebraic;

	                        // Example: e8 -> e8=Q
	                        if (oldAlg != null && !oldAlg.contains("=")) {

	                            lastMove.algebraic =
	                                    oldAlg + "=" + promoPiece;

	                            moveHistoryStrings.set(
	                                    moveHistoryStrings.size() - 1,
	                                    lastMove.algebraic);
	                        }
	                    }

	                    // Remove the original pawn
	                    simPieces.remove(activeP.getIndex());

	                    // Apply changes to the actual board
	                    copyPieces(simPieces, pieces);

	                    updateHistoryDisplay();
	                }

	                // Recalculate check status after promotion
	                whiteInCheck = isKingInCheck(WHITE);
	                blackInCheck = isKingInCheck(BLACK);

	                int opponent =
	                        (currentColor == WHITE)
	                        ? BLACK
	                        : WHITE;

	                // Play promotion sound immediately
	                playSE(6);

	                // Check for game-ending conditions
	                if (isCheckmate(opponent)) {

	                    gameover = true;

	                    new Thread(() -> {
	                        try {
	                            Thread.sleep(850);
	                        } catch (Exception e) {}

	                        // Checkmate sound
	                        playSE(3);

	                    }).start();
	                }
	                else if (isStalemate(opponent) ||
	                         isInsufficientMaterial()) {

	                    stalemate = true;

	                    new Thread(() -> {
	                        try {
	                            Thread.sleep(850);
	                        } catch (Exception e) {}

	                        // Draw sound
	                        playSE(4);

	                    }).start();
	                }
	                else if (isKingInCheck(opponent)) {

	                    // Promotion causes check
	                    new Thread(() -> {
	                        try {
	                            Thread.sleep(850);
	                        } catch (Exception e) {}

	                        // Check sound
	                        playSE(2);

	                    }).start();
	                }

	                // Exit promotion mode
	                activeP = null;
	                promotion = false;

	                // Pass turn to the opponent
	                changePlayer();
	            }
	        }
	    }
	}

	// Reset the game to its initial state
	public void resetGame() {

	    // Clear all piece and history collections
	    pieces.clear();
	    simPieces.clear();
	    promoPieces.clear();

	    moveHistory.clear();
	    moveHistoryStrings.clear();

	    updateHistoryDisplay();

	    // Reset game state variables
	    activeP = null;
	    checkingP = null;
	    castlingP = null;

	    currentColor = WHITE;

	    gameover = false;
	    stalemate = false;
	    promotion = false;

	    whiteInCheck = false;
	    blackInCheck = false;

	    // Clear highlighted move trace
	    lastMoveTrace = null;

	    // Recreate the initial board setup
	    setPieces();
	    copyPieces(pieces, simPieces);

	    // Reset captured piece statistics
	    capturedWhiteCounts.clear();
	    capturedBlackCounts.clear();

	    // Play game start sound
	    playSE(5);

	    // Refresh the display
	    repaint();
	}
	
	// Load a piece image based on its type and color
	private BufferedImage getPieceImage(Type type, int color) {

	    // Determine image prefix: 'w' for White, 'b' for Black
	    String colorPrefix = (color == WHITE) ? "w" : "b";

	    // Convert piece type to lowercase
	    String typeStr = type.toString().toLowerCase();

	    // Build image resource path
	    String path = "/piece/" + colorPrefix + "-" + typeStr + ".png";

	    try {

	        java.io.InputStream is =
	                getClass().getResourceAsStream(path);

	        if (is == null) {

	            System.out.println(
	                    "DEBUG: Could not find image at: " + path);

	            return null;
	        }

	        return javax.imageio.ImageIO.read(is);

	    } catch (Exception e) {

	        e.printStackTrace();
	        return null;
	    }
	}

	// Draw captured pieces and their quantities
	private void drawCapturedPieces(
	        Graphics2D g2,
	        Map<Type, Integer> map,
	        int color,
	        int y) {

	    int x = 800;
	    int iconSize = Board.SQUARE_SIZE / 2;
	    int spacing = 55;

	    for (Map.Entry<Type, Integer> entry : map.entrySet()) {

	        BufferedImage img =
	                getPieceImage(entry.getKey(), color);

	        if (img != null) {

	            // Draw captured piece icon
	            g2.drawImage(
	                    img,
	                    x,
	                    y,
	                    iconSize,
	                    iconSize,
	                    null);

	            // Display quantity if more than one piece was captured
	            if (entry.getValue() > 1) {

	                g2.drawString(
	                        "x" + entry.getValue(),
	                        x + iconSize - 5,
	                        y + iconSize);
	            }
	        }

	        x += spacing;
	    }
	}

	@Override
	public void paintComponent(Graphics g) {

	    super.paintComponent(g);

	    // Update reset button text based on game state
	    if (resetButton != null) {

	        if (gameover || stalemate) {
	            resetButton.setText("New Game");
	        } else {
	            resetButton.setText("Reset");
	        }
	    }

	    Graphics2D g2 = (Graphics2D) g;

	    // Enable high-quality rendering
	    g2.setRenderingHint(
	            RenderingHints.KEY_TEXT_ANTIALIASING,
	            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

	    g2.setRenderingHint(
	            RenderingHints.KEY_INTERPOLATION,
	            RenderingHints.VALUE_INTERPOLATION_BILINEAR);

	    g2.setRenderingHint(
	            RenderingHints.KEY_RENDERING,
	            RenderingHints.VALUE_RENDER_QUALITY);

	    // Draw chess board
	    board.draw(g2);

	    // Highlight the previous move
	    if (lastMoveTrace != null) {

	        g2.setColor(new Color(220, 80, 80, 120));

	        g2.fillRect(
	                lastMoveTrace.oldCol * Board.SQUARE_SIZE,
	                lastMoveTrace.oldRow * Board.SQUARE_SIZE,
	                Board.SQUARE_SIZE,
	                Board.SQUARE_SIZE);

	        g2.fillRect(
	                lastMoveTrace.newCol * Board.SQUARE_SIZE,
	                lastMoveTrace.newRow * Board.SQUARE_SIZE,
	                Board.SQUARE_SIZE,
	                Board.SQUARE_SIZE);
	    }

	    // Draw all pieces
	    for (Piece p : simPieces) {
	        p.draw(g2);
	    }

	    // Draw undo button
	    if (undoBtn != null) {

	        g2.drawImage(
	                undoBtn,
	                undoBtnX,
	                undoBtnY,
	                undoBtnSize,
	                undoBtnSize,
	                null);
	    }

	    // Draw currently selected piece
	    if (activeP != null) {

	        if (canMove) {

	            // Highlight destination square
	            if (isKingInCheck(currentColor)) {

	                g2.setColor(Color.gray);

	            } else {

	                g2.setColor(Color.white);
	            }

	            g2.setComposite(
	                    AlphaComposite.getInstance(
	                            AlphaComposite.SRC_OVER,
	                            0.7f));

	            g2.fillRect(
	                    activeP.col * Board.SQUARE_SIZE,
	                    activeP.row * Board.SQUARE_SIZE,
	                    Board.SQUARE_SIZE,
	                    Board.SQUARE_SIZE);

	            g2.setComposite(
	                    AlphaComposite.getInstance(
	                            AlphaComposite.SRC_OVER,
	                            1f));
	        }

	        // Draw selected piece on top of all elements
	        activeP.draw(g2);
	    }

	    // Draw status messages
	    g2.setRenderingHint(
	            RenderingHints.KEY_TEXT_ANTIALIASING,
	            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

	    g2.setFont(new Font("Book Antiqua", Font.PLAIN, 40));
	    g2.setColor(Color.white);

	    // Promotion selection screen
	    if (promotion) {

	        g2.drawString("Promote to:", 840, 150);

	        for (Piece piece : promoPieces) {

	            g2.drawImage(
	                    piece.image,
	                    piece.getX(piece.col),
	                    piece.getY(piece.row),
	                    Board.SQUARE_SIZE,
	                    Board.SQUARE_SIZE,
	                    null);
	        }
	    }

	    // Game over or stalemate overlay
	    else if (gameover || stalemate) {

	        // Dark transparent overlay
	        g2.setColor(new Color(0, 0, 0, 180));
	        g2.fillRect(0, 0, 784, 784);

	        // Result banner
	        g2.setColor(new Color(30, 30, 30, 230));
	        g2.fillRect(0, 330, 784, 140);

	        // Draw banner border
	        if (gameover) {
	            g2.setColor(new Color(212, 175, 55));
	        } else {
	            g2.setColor(new Color(150, 150, 150));
	        }

	        g2.setStroke(new java.awt.BasicStroke(2));
	        g2.drawRect(0, 330, 784, 140);

	        // Result text
	        Font resultFont =
	                new Font("Segoe UI", Font.BOLD, 60);

	        g2.setFont(resultFont);

	        String resultText = "";

	        if (gameover) {

	            resultText =
	                    (moveHistory.peek().pieceMoved.color == WHITE)
	                    ? "WHITE WINS!"
	                    : "BLACK WINS!";

	        } else {

	            resultText = "STALEMATE";
	        }

	        // Center result text
	        java.awt.FontMetrics fm =
	                g2.getFontMetrics(resultFont);

	        int textWidth = fm.stringWidth(resultText);
	        int x = (784 - textWidth) / 2;

	        int y =
	                330 +
	                ((140 - fm.getHeight()) / 2) +
	                fm.getAscent();

	        // Draw text shadow
	        g2.setColor(new Color(0, 0, 0, 150));
	        g2.drawString(resultText, x + 3, y + 3);

	        // Draw main result text
	        if (gameover) {

	            g2.setColor(new Color(255, 215, 0));

	        } else {

	            g2.setColor(Color.LIGHT_GRAY);
	        }

	        g2.drawString(resultText, x, y);

	        // Draw replay instruction
	        g2.setFont(new Font("Segoe UI", Font.ITALIC, 18));

	        g2.setColor(new Color(200, 200, 200));

	        String subText =
	                "- Click 'New Game' to play again -";

	        int subX =
	                (800 -
	                g2.getFontMetrics().stringWidth(subText))
	                / 2;

	        g2.drawString(subText, subX, y + 40);
	    }

	    // Normal game status display
	    else {

	        if (currentColor == WHITE) {

	            g2.drawString("White's turn", 840, 600);

	            if (whiteInCheck) {

	                g2.setColor(Color.red);

	                g2.drawString("The King", 840, 650);
	                g2.drawString("is in check!", 840, 700);
	            }
	        }
	        else {

	            g2.drawString("Black's turn", 840, 165);

	            if (blackInCheck) {

	                g2.setColor(Color.red);

	                g2.drawString("The King", 840, 65);
	                g2.drawString("is in check!", 840, 115);
	            }
	        }
	    }

	    // Draw captured pieces panel
	    if (!promotion) {

	        g2.setFont(
	                new Font("Book Antiqua", Font.BOLD, 15));

	        g2.setColor(Color.white);

	        drawCapturedPieces(
	                g2,
	                capturedWhiteCounts,
	                WHITE,
	                180);

	        drawCapturedPieces(
	                g2,
	                capturedBlackCounts,
	                BLACK,
	                500);
	    }

	    // Draw separator lines for side panel
	    g2.setColor(new Color(255, 255, 255, 150));
	    g2.setStroke(new java.awt.BasicStroke(1));

	    g2.drawLine(784, 730, 1100, 730);
	    g2.drawLine(784, 0, 784, 784);
	}
}