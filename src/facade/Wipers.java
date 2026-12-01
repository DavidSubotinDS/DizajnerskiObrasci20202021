package facade;

public class Wipers {
	private Car car;

	public Wipers(Car car) {
		this.car = car;
	}

	public String autoStartWipers() {
		if (car.isRaining())
			return "Wipers are on.";
		return "Wipers are off.";
	}

}
