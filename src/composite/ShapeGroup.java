package composite;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import mvc.Shape;

public class ShapeGroup extends Shape {
	private List<Shape> shapes = new ArrayList<Shape>();

	public void add(Shape shape) {
		shapes.add(shape);
	}

	public void remove(Shape shape) {
		shapes.remove(shape);
	}

	@Override
	public void draw(Graphics graphics) {
		Iterator<Shape> shapeIterator = shapes.iterator();
		while (shapeIterator.hasNext()) {
			shapeIterator.next().draw(graphics);
		}
	}

}
