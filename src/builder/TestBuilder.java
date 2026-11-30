package builder;

public class TestBuilder {

	public static void main(String[] args) {
		Sandwich.Builder builder = new Sandwich.Builder("integralna");

		builder.spread("pavlaka").spread("tzatziki").meat("pecenica").salad("zelena").meat("suvi vrat")
				.dressing("kecap").spread("urnebes");

		Sandwich sandwich = builder.build();

		System.out.println(sandwich);

		Sandwich secondSandwich = builder.meat("abc").spread("abc").build();

	}

}
