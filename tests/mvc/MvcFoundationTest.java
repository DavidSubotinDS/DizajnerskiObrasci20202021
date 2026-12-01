package mvc;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.SwingUtilities;

public class MvcFoundationTest {

	public static void main(String[] args) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			clickAddsExactlyOnePoint();
			modelOwnsTheShapeList();
			viewReflectsModelChangesAndClearsRemovedShapes();
			viewPreservesDrawingOrderAfterResize();
		});
		System.out.println("PASS: 4 MVC foundation checks.");
	}

	private static void clickAddsExactlyOnePoint() {
		DrawingModel model = new DrawingModel();
		DrawingView view = new DrawingView(model);
		DrawingController controller = new DrawingController(model, view);

		controller.mouseClicked(clickAt(view, 80, 60));
		check(model.getShapes().size() == 1, "One click must add exactly one shape.");
		check(model.get(0) instanceof Point, "The click must create a point.");
		Point firstPoint = (Point) model.get(0);
		check(firstPoint.getX() == 80 && firstPoint.getY() == 60,
				"Point coordinates must match the click within the canvas.");
		check(Color.RED.equals(firstPoint.getColor()), "The point must use the current red color.");

		controller.mouseClicked(clickAt(view, 120, 100));
		check(model.getShapes().size() == 2, "Two clicks must add two shapes without demo groups.");
	}

	private static void modelOwnsTheShapeList() {
		DrawingModel model = new DrawingModel();
		List<Shape> shapes = model.getShapes();
		Point point = new Point(40, 40, Color.RED);

		model.add(point);
		check(shapes.size() == 1 && shapes.get(0) == point,
				"The read-only view must reflect changes made through the model.");

		try {
			shapes.clear();
			throw new AssertionError("External code must not modify the model's shape list.");
		} catch (UnsupportedOperationException expected) {
			check(model.getShapes().size() == 1, "The original list must remain intact.");
		}

		model.remove(point);
		check(shapes.isEmpty(), "Removing through the model must update the read-only view.");
	}

	private static void viewReflectsModelChangesAndClearsRemovedShapes() {
		DrawingModel model = new DrawingModel();
		DrawingView view = new DrawingView(model);

		view.setSize(160, 120);

		BufferedImage image = new BufferedImage(160, 120, BufferedImage.TYPE_INT_RGB);
		Point point = new Point(80, 60, Color.RED);

		paint(view, image);
		check(image.getRGB(80, 60) == Color.WHITE.getRGB(), "The initial canvas must be blank.");
		model.add(point);

		paint(view, image);
		check(image.getRGB(80, 60) == Color.RED.getRGB(),
				"The view must render changes to the model supplied to its constructor.");
		model.remove(point);

		paint(view, image);
		check(image.getRGB(80, 60) == Color.WHITE.getRGB(),
				"Repainting must clear pixels belonging to a removed shape.");
	}

	private static void viewPreservesDrawingOrderAfterResize() {
		DrawingModel model = new DrawingModel();
		DrawingView view = new DrawingView(model);

		model.add(new Point(80, 60, Color.RED));
		model.add(new Point(80, 60, Color.BLUE));
		view.setSize(160, 120);

		BufferedImage initialImage = new BufferedImage(160, 120, BufferedImage.TYPE_INT_RGB);

		paint(view, initialImage);
		check(initialImage.getRGB(80, 60) == Color.BLUE.getRGB(),
				"Shapes later in the list must be drawn over earlier shapes.");

		view.setSize(300, 240);

		BufferedImage resizedImage = new BufferedImage(300, 240, BufferedImage.TYPE_INT_RGB);

		paint(view, resizedImage);
		check(resizedImage.getRGB(80, 60) == Color.BLUE.getRGB(),
				"Resizing must preserve the drawing and its order.");
		check(resizedImage.getRGB(250, 200) == Color.WHITE.getRGB(),
				"New canvas space must have a clean background.");
	}

	private static MouseEvent clickAt(DrawingView view, int x, int y) {
		return new MouseEvent(view, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(),
				0, x, y, 1, false, MouseEvent.BUTTON1);
	}

	private static void paint(DrawingView view, BufferedImage image) {
		Graphics graphics = image.getGraphics();
		try {
			view.paint(graphics);
		} finally {
			graphics.dispose();
		}
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
