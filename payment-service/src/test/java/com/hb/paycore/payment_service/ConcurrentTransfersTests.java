package com.hb.paycore.payment_service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.expectThrows;

public class ConcurrentTransfersTests {

	@Test
	public void waitsForEveryOverlappingTransfer() throws Exception {
		int transferCount = 20;
		var overlap = new CyclicBarrier(transferCount);
		var completed = new AtomicInteger();
		Callable<Void> transfer = () -> {
			overlap.await();
			completed.incrementAndGet();
			return null;
		};

		ConcurrentTransfers.run(Collections.nCopies(transferCount, transfer), Duration.ofSeconds(5));

		assertEquals(completed.get(), transferCount);
	}

	@Test
	public void surfacesWorkerFailure() {
		var cause = new IllegalStateException("transfer failed");
		Callable<Void> transfer = () -> {
			throw cause;
		};

		var failure = expectThrows(ExecutionException.class,
				() -> ConcurrentTransfers.run(List.of(transfer), Duration.ofSeconds(5)));

		assertSame(failure.getCause(), cause);
	}

	@Test
	public void failsWhenATransferDoesNotFinish() {
		var blocked = new CountDownLatch(1);
		Callable<Void> transfer = () -> {
			blocked.await();
			return null;
		};

		expectThrows(AssertionError.class,
				() -> ConcurrentTransfers.run(List.of(transfer), Duration.ofMillis(100)));
	}
}
