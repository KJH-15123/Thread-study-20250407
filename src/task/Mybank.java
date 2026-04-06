package task;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Mybank {

	private int money;
	private NumberFormat cf;
	private final ReadWriteLock rwLock = new ReentrantReadWriteLock(true);

	public Mybank(int money) {

		this.cf = NumberFormat.getCurrencyInstance(Locale.KOREA);

		this.money = money;

		System.out.printf("현재 돈 : %s%n", cf.format(this.money));
	}

	public void useMoney(int use) {
		try {
			// 쓰기 락 (Write Lock): 수정 시에는 독점권을 행사
			if (rwLock.writeLock().tryLock(2, TimeUnit.SECONDS)) {
				try {
					System.out.printf("[%s] [WriteLock 획득] 출금 작업을 시작합니다.%n", Thread.currentThread().getName());
					money = money - use;
					try {
						Thread.sleep(100);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				} finally {
					System.out.printf("[%s] [WriteLock 해제] 작업을 마치고 락을 해제합니다.%n", Thread.currentThread().getName());
					rwLock.writeLock().unlock();
				}
			} else {
				System.err.printf("[%s] 쓰기 락 실패: 서버 혼잡으로 출금이 취소되었습니다.%n", Thread.currentThread().getName());
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public int MyMoney() {
		try {
			// 읽기 락 (Read Lock): 조회 시에는 여러 스레드의 동시 접근을 허용
			if (rwLock.readLock().tryLock(2, TimeUnit.SECONDS)) {
				try {
					// 조회 시에도 로그를 남겨 동시 접근을 확인합니다.
					System.out.printf("[%s] [ReadLock 획득] 잔액을 조회합니다.%n", Thread.currentThread().getName());
					return money;
				} finally {
					rwLock.readLock().unlock();
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		return money;
	}
}
