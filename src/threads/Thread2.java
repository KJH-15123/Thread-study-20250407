package threads;

import java.util.function.Supplier;
import task.Mybank;

public class Thread2 implements Supplier<Integer> {

	private Mybank bank;

	public Thread2(Mybank bank) {
		this.bank = bank;
	}

	@Override
	public Integer get() {
		System.out.println("스레드2 시작");

		for (int i = 0; i < 3; i++) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			bank.useMoney(1000);
			System.out.println("스레드2 실행 : 남은돈 = " + bank.MyMoney());
		}
		return bank.MyMoney(); // 최종 잔액 반환
	}

}
