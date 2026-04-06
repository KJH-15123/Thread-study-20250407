package threads;

import java.util.function.Supplier;
import task.Mybank;

public class Thread1 implements Supplier<Integer> {

	private Mybank bank;

	public Thread1(Mybank bank) {
		this.bank = bank;
	}

	@Override
	public Integer get() {
		System.out.println("스레드1 시작");

		// 내 통장에서 1원씩 1초단위로 3번 빼내는 로직
		for (int i = 0; i < 3; i++) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			bank.useMoney(1);
			System.out.println("스레드1 실행 : 남은돈 = " + bank.MyMoney());
		}
		return bank.MyMoney(); // 최종 잔액 반환
	}

}