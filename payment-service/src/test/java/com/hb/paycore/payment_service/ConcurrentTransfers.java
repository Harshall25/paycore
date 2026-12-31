package com.hb.paycore.payment_service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

final class ConcurrentTransfers {

	private ConcurrentTransfers() {
	}

	static void run(List<? extends Callable<Void>> transfers, Duration timeout)
			throws InterruptedException, ExecutionException {
		var start = new CyclicBarrier(transfers.size());
		var workers = new ArrayList<Callable<Void>>(transfers.size());
		for (var transfer : transfers) {
			workers.add(() -> {
				start.await();
				return transfer.call();
			});
		}

		var executor = Executors.newVirtualThreadPerTaskExecutor();
		try {
			var results = executor.invokeAll(workers, timeout.toNanos(), TimeUnit.NANOSECONDS);
			if (results.stream().anyMatch(result -> result.isCancelled())) {
				throw new AssertionError("Concurrent transfers exceeded " + timeout);
			}
			for (var result : results) {
				result.get();
			}
		} finally {
			executor.shutdownNow();
		}
	}
}
