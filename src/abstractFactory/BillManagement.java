package abstractFactory;

import methodFactory.Bill;

public class BillManagement {
	Bill bill;
	BillFactory billFactory;

	public BillManagement(BillFactory billFactory) {
		this.billFactory = billFactory;
	}

	public void processBill(String type) {
		bill = billFactory.createBill(type);

		bill.calculateTotal();
		bill.pay();
	}
}
