package main;

import java.awt.Color;
import java.awt.Graphics2D;

public class Board {
	
	// Number of columns and rows on a standard chessboard
	final int MAX_COL = 8;
	final int MAX_ROW = 8;
	
	// Size of each square in pixels
	public static final int SQUARE_SIZE = 98;

	// Half square size, useful for coordinate calculations
	public static final int HALF_SQUARE_SIZE = SQUARE_SIZE / 2;
	
	
	// Draw the chessboard and coordinate labels
	public void draw(Graphics2D g2) {

	    // Used to alternate square colors
	    int c = 0;

	    for (int row = 0; row < MAX_ROW; row++) {
	        for (int col = 0; col < MAX_COL; col++) {

	            // Set square color (light or dark)
	            if (c == 0) {
	                g2.setColor(new Color(194, 204, 237));
	                c = 1;
	            } else {
	                g2.setColor(new Color(56, 97, 181));
	                c = 0;
	            }

	            // Draw the square
	            g2.fillRect(
	                col * SQUARE_SIZE,
	                row * SQUARE_SIZE,
	                SQUARE_SIZE,
	                SQUARE_SIZE
	            );

	            // Draw board coordinates
	            g2.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
	            
	            // Draw rank numbers (8–1) on the left side
	            if (col == 0) {
	                g2.setColor(
	                    c == 1
	                    ? new Color(56, 97, 181)
	                    : new Color(194, 204, 237)
	                );

	                g2.drawString(
	                    String.valueOf(8 - row),
	                    col * SQUARE_SIZE + 5,
	                    row * SQUARE_SIZE + 20
	                );
	            }
	            
	            // Draw file letters (a–h) at the bottom
	            if (row == MAX_ROW - 1) {
	                g2.setColor(
	                    c == 1
	                    ? new Color(56, 97, 181)
	                    : new Color(194, 204, 237)
	                );

	                g2.drawString(
	                    String.valueOf((char)('a' + col)),
	                    col * SQUARE_SIZE + SQUARE_SIZE - 15,
	                    row * SQUARE_SIZE + SQUARE_SIZE - 6
	                );
	            }
	        }

	        // Alternate the starting color for the next row
	        c = (c == 0) ? 1 : 0;
	    }
	}
}