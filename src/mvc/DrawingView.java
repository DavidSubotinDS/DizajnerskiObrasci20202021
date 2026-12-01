package mvc;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Objects;

import javax.swing.JPanel;

public class DrawingView extends JPanel {
	private final DrawingModel model;

	public DrawingView(DrawingModel model) {
		this.model = Objects.requireNonNull(model, "model");
		setBackground(Color.WHITE);
		setOpaque(true);
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		Graphics drawingGraphics = graphics.create();
		try {
			for (Shape shape : model.getShapes()) {
				shape.draw(drawingGraphics);
			}
		} finally {
			drawingGraphics.dispose();
		}
	}

}
