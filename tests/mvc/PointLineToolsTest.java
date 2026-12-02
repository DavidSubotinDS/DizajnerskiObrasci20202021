package mvc;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.SwingUtilities;

public class PointLineToolsTest {

	public static void main(String[] args) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			lineNeedsTwoClicks();
			successiveLinesUseIndependentClickPairs();
			toolSwitchCancelsPendingLine();
			cancellationStartsAFreshLine();
			reselectingTheSameToolPreservesPendingLine();
			onlyLeftClicksDraw();
			viewRendersLinesAfterRepaintAndResize();
			coincidentLineEndpointsAreAccepted();
		});
		System.out.println("PASS: 8 Point/Line tool checks.");
	}

	private static void lineNeedsTwoClicks() {
		Fixture fixture = new Fixture();

		check(fixture.controller.getSelectedTool() == DrawingTool.POINT, "Point must be the default tool.");

		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(100, 80);

		check(fixture.model.getShapes().isEmpty(), "The first line click must not add a shape.");

		fixture.view.setSize(160, 120);

		check(paint(fixture.view).getRGB(100, 80) == Color.WHITE.getRGB(),
				"An unfinished line must not render a standalone point.");
		fixture.click(20, 30);

		check(fixture.model.getShapes().size() == 1, "Two line clicks must add exactly one shape.");
		checkLine(fixture.model.get(0), 100, 80, 20, 30);
	}

	private static void successiveLinesUseIndependentClickPairs() {
		Fixture fixture = new Fixture();

		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(10, 20);
		fixture.click(30, 40);
		fixture.click(50, 60);

		check(fixture.model.getShapes().size() == 1, "A third click must only begin the next line.");

		fixture.click(70, 80);
		check(fixture.model.getShapes().size() == 2, "Four clicks must create two independent lines.");
		checkLine(fixture.model.get(0), 10, 20, 30, 40);
		checkLine(fixture.model.get(1), 50, 60, 70, 80);
		Line first = (Line) fixture.model.get(0);
		Line second = (Line) fixture.model.get(1);
		check(first.getEndPoint() != second.getStartPoint(), "Consecutive lines must not share endpoints.");
	}

	private static void toolSwitchCancelsPendingLine() {
		Fixture fixture = new Fixture();
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(10, 20);
		fixture.controller.selectTool(DrawingTool.POINT);
		check(fixture.model.getShapes().isEmpty(), "Switching tools must discard the unfinished line.");
		fixture.click(30, 40);
		check(fixture.model.getShapes().size() == 1 && fixture.model.get(0) instanceof Point,
				"A Point click after switching tools must create only a point.");
		Point point = (Point) fixture.model.get(0);
		checkPoint(point, 30, 40);
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(50, 60);
		check(fixture.model.getShapes().size() == 1, "Returning to Line must start a fresh pair.");
		fixture.click(70, 80);
		checkLine(fixture.model.get(1), 50, 60, 70, 80);
		check(fixture.model.get(0) == point, "Cancellation must preserve previously completed shapes.");

		fixture.click(90, 100);
		fixture.controller.selectTool(DrawingTool.POINT);
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(110, 120);
		check(fixture.model.getShapes().size() == 2, "Even a switch without drawing must cancel the start.");
		fixture.click(130, 140);
		checkLine(fixture.model.get(2), 110, 120, 130, 140);
	}

	private static void cancellationStartsAFreshLine() {
		Fixture fixture = new Fixture();
		fixture.click(5, 5);
		fixture.controller.cancelDrawing();
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(10, 20);
		fixture.controller.cancelDrawing();
		fixture.controller.cancelDrawing();
		check(fixture.controller.getSelectedTool() == DrawingTool.LINE,
				"Cancellation must keep the active tool.");
		check(fixture.model.getShapes().size() == 1, "Cancellation must preserve the completed point.");
		fixture.click(30, 40);
		check(fixture.model.getShapes().size() == 1, "The next click after cancellation must begin a line.");
		fixture.click(50, 60);
		checkLine(fixture.model.get(1), 30, 40, 50, 60);
		fixture.controller.cancelDrawing();
		check(fixture.model.getShapes().size() == 2, "Cancelling with no pending line must do nothing.");
	}

	private static void reselectingTheSameToolPreservesPendingLine() {
		Fixture fixture = new Fixture();
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(10, 20);
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(30, 40);
		check(fixture.model.getShapes().size() == 1, "Reselecting Line must not count as switching tools.");
		checkLine(fixture.model.get(0), 10, 20, 30, 40);
	}

	private static void onlyLeftClicksDraw() {
		Fixture fixture = new Fixture();
		fixture.click(10, 20, MouseEvent.BUTTON3);
		fixture.click(10, 20, MouseEvent.BUTTON2);
		check(fixture.model.getShapes().isEmpty(), "Non-left clicks must not create points.");
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(10, 20, MouseEvent.BUTTON3);
		fixture.click(30, 40);
		fixture.click(50, 60, MouseEvent.BUTTON2);
		fixture.click(50, 60, MouseEvent.BUTTON3);
		check(fixture.model.getShapes().isEmpty(), "Non-left clicks must neither start nor finish lines.");
		fixture.click(70, 80);
		checkLine(fixture.model.get(0), 30, 40, 70, 80);
	}

	private static void viewRendersLinesAfterRepaintAndResize() {
		Fixture fixture = new Fixture();
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(20, 40);
		fixture.click(100, 40);
		fixture.view.setSize(160, 120);
		BufferedImage image = paint(fixture.view);
		check(image.getRGB(20, 40) == Color.RED.getRGB(), "A line must include its start pixel.");
		check(image.getRGB(60, 40) == Color.RED.getRGB(), "A line must render between its endpoints.");
		check(image.getRGB(100, 40) == Color.RED.getRGB(), "A line must include its end pixel.");
		check(image.getRGB(20, 39) == Color.WHITE.getRGB(), "Line endpoints must not render point markers.");
		fixture.model.add(new Point(60, 40, Color.BLUE));
		fixture.view.setSize(300, 240);
		image = paint(fixture.view);
		check(image.getRGB(40, 40) == Color.RED.getRGB(), "Repaint after resize must preserve the line.");
		check(image.getRGB(60, 40) == Color.BLUE.getRGB(), "Later shapes must render over lines.");
		check(image.getRGB(250, 200) == Color.WHITE.getRGB(), "Expanded canvas space must remain clean.");
		fixture.model.remove(fixture.model.get(0));
		image = paint(fixture.view);
		check(image.getRGB(40, 40) == Color.WHITE.getRGB(), "Removing a line must clear its pixels.");
		check(image.getRGB(60, 40) == Color.BLUE.getRGB(), "Removing a line must preserve other shapes.");
	}

	private static void coincidentLineEndpointsAreAccepted() {
		Fixture fixture = new Fixture();
		fixture.controller.selectTool(DrawingTool.LINE);
		fixture.click(40, 40);
		fixture.click(40, 40);
		check(fixture.model.getShapes().size() == 1, "Two clicks at the same location must complete a line.");
		checkLine(fixture.model.get(0), 40, 40, 40, 40);
		fixture.view.setSize(80, 80);
		check(paint(fixture.view).getRGB(40, 40) == Color.RED.getRGB(), "A zero-length line must render a pixel.");
	}

	private static void checkLine(Shape shape, int startX, int startY, int endX, int endY) {
		check(shape instanceof Line, "The completed shape must be a line.");
		Line line = (Line) shape;
		checkPoint(line.getStartPoint(), startX, startY);
		checkPoint(line.getEndPoint(), endX, endY);
		check(Color.RED.equals(line.getColor()), "Lines must use the existing red drawing color.");
	}

	private static void checkPoint(Point point, int x, int y) {
		check(point.getX() == x && point.getY() == y, "Coordinates must match the canvas click.");
	}

	private static BufferedImage paint(DrawingView view) {
		BufferedImage image = new BufferedImage(view.getWidth(), view.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics graphics = image.getGraphics();
		try {
			view.paint(graphics);
		} finally {
			graphics.dispose();
		}
		return image;
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	private static class Fixture {
		private final DrawingModel model = new DrawingModel();
		private final DrawingView view = new DrawingView(model);
		private final DrawingController controller = new DrawingController(model, view);

		private void click(int x, int y) {
			click(x, y, MouseEvent.BUTTON1);
		}

		private void click(int x, int y, int button) {
			controller.mouseClicked(new MouseEvent(view, MouseEvent.MOUSE_CLICKED,
					System.currentTimeMillis(), 0, x, y, 1, false, button));
		}
	}
}
