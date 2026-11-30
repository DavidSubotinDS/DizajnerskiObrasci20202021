package mvc;

import java.awt.Color;
import java.awt.event.MouseEvent;

import composite.ShapeGroup;

public class DrawingController {
	private DrawingModel model;
	private DrawingFrame frame;

	public DrawingController(DrawingModel model, DrawingFrame frame) {
		this.model = model;
		this.frame = frame;
	}

	public void mouseClicked(MouseEvent mouseEvent) {
		Point point = new Point(mouseEvent.getX(), mouseEvent.getY(), Color.RED);
		model.add(point);

		ShapeGroup shapeGroup = new ShapeGroup();
		Point firstPoint = new Point(20, 20, Color.BLUE);
		Point secondPoint = new Point(30, 20, Color.BLUE);
		Point thirdPoint = new Point(25, 12, Color.BLUE);

		shapeGroup.add(firstPoint);
		shapeGroup.add(secondPoint);
		shapeGroup.add(thirdPoint);

		model.add(shapeGroup);

		frame.repaint();
	}

}
