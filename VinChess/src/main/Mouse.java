package main;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Mouse extends MouseAdapter {
	
	// Current mouse position
	public int x, y;

	// Indicates whether the mouse button is currently pressed
	public boolean pressed;
	
	@Override
	public void mousePressed(MouseEvent e) {

		// Set the pressed flag when the mouse button is pressed
		pressed = true;
	}

	@Override
	public void mouseReleased(MouseEvent e) {

		// Clear the pressed flag when the mouse button is released
		pressed = false;
	}

	@Override
	public void mouseDragged(MouseEvent e) {

		// Update mouse coordinates while dragging
		x = e.getX();
		y = e.getY();
	}

	@Override
	public void mouseMoved(MouseEvent e) {

		// Update mouse coordinates while moving
		x = e.getX();
		y = e.getY();
	}
}