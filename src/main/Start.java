package main;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import task.Mybank;
import threads.Thread1;
import threads.Thread2;

public class Start {

	public static void main(String[] args) {

		Mybank mb = new Mybank(100000);

		// 우리가 만든 스레드 풀을 그대로 활용
		ExecutorService service = Executors.newFixedThreadPool(2);

		System.out.println("--- 클래스 기반 비동기 파이프라인 작업을 제출합니다 ---");

		// 1. Thread1 객체를 이용한 비동기 작업 시작
		CompletableFuture.supplyAsync(new Thread1(mb), service)
		// 2. 데이터 가공 (성공 시 실행)
		.thenApply(balance -> {
			return "인출스레드1 리포트: [최종 잔액 " + balance + "원]";
		})
		// 3. 우아한 예외 처리
		.exceptionally(ex -> {
			System.err.println("에러 감지: " + ex.getMessage());
			return "시스템 장애로 인해 대체 데이터를 반환합니다.";
		})
		// 4. 최종 결과 출력
		.thenAccept(finalResult -> {
			System.out.println(finalResult);
		});

		// Thread2 객체를 이용한 비동기 작업 시작
		CompletableFuture.supplyAsync(new Thread2(mb), service)
		.thenAccept(balance -> System.out.println("인출스레드2 완료. 남은 돈: " + balance));

		// 리소스 해제
		service.shutdown();

		try {
			if (!service.awaitTermination(30, TimeUnit.SECONDS)) {
				service.shutdownNow();
			}
		} catch (InterruptedException e) {
			service.shutdownNow();
			Thread.currentThread().interrupt();
		}

		System.out.println("--- 메인 스레드는 비동기 예약을 마치고 다음 업무를 봅니다. ---");
	}
}
