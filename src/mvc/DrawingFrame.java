package mvc;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

import javax.swing.JFrame;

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
		getContentPane().add(view, BorderLayout.CENTER);
		setSize(600, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
	}

	public DrawingView getView() {
		return view;
	}

}
