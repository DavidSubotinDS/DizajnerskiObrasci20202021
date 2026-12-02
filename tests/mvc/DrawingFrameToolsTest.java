package mvc;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Requires a graphical desktop; the controller/rendering suites also run headlessly. */
public class DrawingFrameToolsTest {

	public static void main(String[] args) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			withFrame(DrawingFrameToolsTest::visibleToolsDriveCanvasClicks);
			withFrame(DrawingFrameToolsTest::escapeBindingCancelsPendingLine);
			toolbarReflectsInitialControllerTool();
		});
		System.out.println("PASS: 3 Swing tool wiring checks.");
	}

	private static void visibleToolsDriveCanvasClicks(Fixture fixture) {
		check(fixture.point.isVisible() && fixture.line.isVisible(), "Both tools must be visible.");
		check(fixture.point.isSelected() && !fixture.line.isSelected(), "Point must be visibly selected initially.");

		fixture.click(20, 30);
		check(fixture.model.getShapes().size() == 1 && fixture.model.get(0) instanceof Point,
				"The frame must forward canvas clicks to the Point tool.");
		fixture.line.doClick(0);

		check(fixture.line.isSelected() && !fixture.point.isSelected(), "Only Line must be selected after switching.");
		check(fixture.controller.getSelectedTool() == DrawingTool.LINE, "The Line button must select the controller tool.");

		fixture.click(40, 50);
		check(fixture.model.getShapes().size() == 1, "The first Line click must leave the model unchanged.");
		fixture.line.doClick(0);
		check(fixture.line.isSelected(), "Clicking the active tool must keep it selected.");

		fixture.click(60, 70);
		check(fixture.model.getShapes().size() == 2 && fixture.model.get(1) instanceof Line,
				"The second Line click must create a line even after reselecting Line.");
		fixture.click(80, 90);
		fixture.point.doClick(0);
		check(fixture.point.isSelected() && !fixture.line.isSelected(), "Only Point must be selected after switching back.");
		fixture.line.doClick(0);
		fixture.click(100, 110);
		check(fixture.model.getShapes().size() == 2, "Toolbar switches must discard the pending line.");
	}

	private static void escapeBindingCancelsPendingLine(Fixture fixture) {
		fixture.line.doClick(0);
		fixture.click(20, 30);

		Object actionKey = fixture.frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
				.get(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
		check(actionKey != null, "Escape must be bound at window scope, including toolbar focus.");
		Action cancel = fixture.frame.getRootPane().getActionMap().get(actionKey);
		check(cancel != null && cancel.isEnabled(), "Escape must resolve to an enabled action.");
		cancel.actionPerformed(new ActionEvent(fixture.line, ActionEvent.ACTION_PERFORMED, "Escape"));

		check(fixture.line.isSelected() && fixture.controller.getSelectedTool() == DrawingTool.LINE,
				"Escape must preserve the visibly active Line tool.");
		fixture.click(40, 50);

		check(fixture.model.getShapes().isEmpty(), "The click after Escape must start a fresh line.");
		fixture.click(60, 70);
		Line line = (Line) fixture.model.get(0);

		check(line.getStartPoint().getX() == 40 && line.getStartPoint().getY() == 50,
				"Escape must discard the original start coordinates.");
		check(line.getEndPoint().getX() == 60 && line.getEndPoint().getY() == 70,
				"The fresh line must end at the next click.");
		cancel.actionPerformed(new ActionEvent(fixture.point, ActionEvent.ACTION_PERFORMED, "Escape"));
		check(fixture.model.getShapes().size() == 1, "Escape must preserve completed lines.");
	}

	private static void toolbarReflectsInitialControllerTool() {
		DrawingModel model = new DrawingModel();
		DrawingView view = new DrawingView(model);
		DrawingController controller = new DrawingController(model, view);
		controller.selectTool(DrawingTool.LINE);
		DrawingFrame frame = new DrawingFrame(view, controller);
		try {
			JToolBar toolBar = toolBar(frame);
			check(!((JToggleButton) toolBar.getComponent(0)).isSelected()
					&& ((JToggleButton) toolBar.getComponent(1)).isSelected(),
					"The toolbar must reflect a controller configured before frame construction.");
		} finally {
			frame.dispose();
		}
	}

	private static JToolBar toolBar(DrawingFrame frame) {
		BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
		return (JToolBar) layout.getLayoutComponent(BorderLayout.NORTH);
	}

	private static void withFrame(Consumer<Fixture> test) {
		Fixture fixture = new Fixture();
		try {
			test.accept(fixture);
		} finally {
			fixture.frame.dispose();
		}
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
		private final DrawingFrame frame = new DrawingFrame(view, controller);
		private final JToggleButton point = (JToggleButton) toolBar(frame).getComponent(0);
		private final JToggleButton line = (JToggleButton) toolBar(frame).getComponent(1);

		private Fixture() {
			check("Point".equals(point.getText()) && "Line".equals(line.getText()),
					"The toolbar must visibly label both tools.");
		}

		private void click(int x, int y) {
			view.dispatchEvent(new MouseEvent(view, MouseEvent.MOUSE_CLICKED,
					System.currentTimeMillis(), 0, x, y, 1, false, MouseEvent.BUTTON1));
		}
	}
}
