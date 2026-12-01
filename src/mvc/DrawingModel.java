package mvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DrawingModel {
	private final List<Shape> shapes = new ArrayList<Shape>();

	public List<Shape> getShapes() {
		return Collections.unmodifiableList(shapes);
	}

	public void add(Shape shape) {
		shapes.add(shape);
	}

	public void remove(Shape shape) {
		shapes.remove(shape);
	}

	public Shape get(int index) {
		return shapes.get(index);
	}

}
