package mvc;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.util.Objects;

public class DrawingController {
	private final DrawingModel model;
	private final DrawingView view;

	public DrawingController(DrawingModel model, DrawingView view) {
		this.model = Objects.requireNonNull(model, "model");
		this.view = Objects.requireNonNull(view, "view");
	}

	public void mouseClicked(MouseEvent mouseEvent) {
		Point point = new Point(mouseEvent.getX(), mouseEvent.getY(), Color.RED);
		model.add(point);

		view.repaint();
	}

}
