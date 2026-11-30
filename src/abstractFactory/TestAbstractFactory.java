package abstractFactory;

public class TestAbstractFactory {

	public static void main(String[] args) {
		BillFactory billFactory = new HomeBillFactory();
		BillManagement billManagement = new BillManagement(billFactory);

		billManagement.processBill("kindergarten");
	}

}
