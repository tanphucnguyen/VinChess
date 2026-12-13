package main;

import javax.swing.JFrame;

public class Main {
	
	public static void main(String[] args) {
		
		// Create the main game window
		JFrame window = new JFrame("Chess");

		// Exit the application when the window is closed
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		// Prevent the user from resizing the window
		window.setResizable(false);
		
		// Create and add the game panel to the window
		GamePanel gp = new GamePanel();
		window.add(gp);

		// Resize the window to fit its contents
		window.pack();
		
		// Center the window on the screen
		window.setLocationRelativeTo(null);

		// Display the window
		window.setVisible(true);
		
		// Start the game loop
		gp.launchGame();
	}
}