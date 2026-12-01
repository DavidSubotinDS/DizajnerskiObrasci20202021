package mvc;

import javax.swing.SwingUtilities;

public class DrawingApp {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(DrawingApp::createAndShowGui);
	}

	private static void createAndShowGui() {
		DrawingModel model = new DrawingModel();
		DrawingView view = new DrawingView(model);
		DrawingController controller = new DrawingController(model, view);
		DrawingFrame frame = new DrawingFrame(view, controller);

		frame.setVisible(true);
	}

}
