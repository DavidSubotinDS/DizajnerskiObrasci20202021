package facade;

public class CarFacade {
	private Car car;

	private Unlock unlock;
	private Contact contact;
	private Wipers wipers;
	private Radio radio;

	public CarFacade(Car car, int remoteCode, String carKey) {
		this.car = car;
		unlock = new Unlock(car, remoteCode);
		contact = new Contact(car, carKey);
		wipers = new Wipers(car);
		radio = new Radio(car);
	}

	public String startTheCar() {
		if (unlock.unlockTheCar())
			if (contact.giveContact()) {
				wipers.autoStartWipers();
				radio.autoTurnOnRadio();
			}

		return unlock.getMessage() + " " + contact.getMessage() + " " + wipers.autoStartWipers() + " "
				+ radio.autoTurnOnRadio();
	}

}
