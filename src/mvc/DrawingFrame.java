package mvc;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

public class DrawingFrame extends JFrame {
	private final DrawingView view;
	private final DrawingController controller;

	public DrawingFrame(DrawingView view, DrawingController controller) {
		super("Dizajnerski Obrasci - David Subotin IT4072022");
		this.view = Objects.requireNonNull(view, "view");
		this.controller = Objects.requireNonNull(controller, "controller");

		view.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent mouseEvent) {
				DrawingFrame.this.controller.mouseClicked(mouseEvent);
			}
		});
		getContentPane().add(createToolBar(), BorderLayout.NORTH);
		getContentPane().add(view, BorderLayout.CENTER);
		getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
				.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelDrawing");
		getRootPane().getActionMap().put("cancelDrawing", new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent event) {
				DrawingFrame.this.controller.cancelDrawing();
			}
		});
		setSize(600, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
	}

	private JToolBar createToolBar() {
		JToolBar toolBar = new JToolBar("Drawing tools");
		toolBar.setFloatable(false);
		ButtonGroup tools = new ButtonGroup();
		addToolButton(toolBar, tools, "Point", DrawingTool.POINT);
		addToolButton(toolBar, tools, "Line", DrawingTool.LINE);
		return toolBar;
	}

	private void addToolButton(JToolBar toolBar, ButtonGroup tools, String label, DrawingTool tool) {
		JToggleButton button = new JToggleButton(label, controller.getSelectedTool() == tool);
		button.addActionListener(event -> controller.selectTool(tool));
		tools.add(button);
		toolBar.add(button);
	}

	public DrawingView getView() {
		return view;
	}

}
