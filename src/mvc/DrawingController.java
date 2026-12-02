package mvc;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.util.Objects;

import javax.swing.SwingUtilities;

public class DrawingController {
	private final DrawingModel model;
	private final DrawingView view;
	private DrawingTool selectedTool = DrawingTool.POINT;
	private Point pendingLineStart;

	public DrawingController(DrawingModel model, DrawingView view) {
		this.model = Objects.requireNonNull(model, "model");
		this.view = Objects.requireNonNull(view, "view");
	}

	public DrawingTool getSelectedTool() {
		return selectedTool;
	}

	public void selectTool(DrawingTool tool) {
		Objects.requireNonNull(tool, "tool");
		if (selectedTool != tool) {
			cancelDrawing();
			selectedTool = tool;
		}
	}

	public void cancelDrawing() {
		pendingLineStart = null;
	}

	public void mouseClicked(MouseEvent mouseEvent) {
		if (!SwingUtilities.isLeftMouseButton(mouseEvent)) {
			return;
		}

		Point point = new Point(mouseEvent.getX(), mouseEvent.getY(), Color.RED);
		if (selectedTool == DrawingTool.POINT) {
			model.add(point);
		} else if (pendingLineStart == null) {
			pendingLineStart = point;
			return;
		} else {
			model.add(new Line(pendingLineStart, point, Color.RED));
			pendingLineStart = null;
		}

		view.repaint();
	}

}
