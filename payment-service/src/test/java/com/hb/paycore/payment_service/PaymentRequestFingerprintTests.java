package com.hb.paycore.payment_service;

import java.nio.charset.StandardCharsets;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;

public class PaymentRequestFingerprintTests {

	@Test
	public void hashesTheOriginalBytesAsLowercaseHex() {
		assertEquals(PaymentRequestFingerprint.sha256(bytes("abc")),
				"ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
		assertEquals(PaymentRequestFingerprint.sha256(new byte[0]),
				"e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
	}

	@Test
	public void givesIdenticalRetriesTheSameFingerprint() {
		String body = "{\"amount\":500,\"note\":\"café\"}";

		assertEquals(PaymentRequestFingerprint.sha256(bytes(body)),
				PaymentRequestFingerprint.sha256(bytes(body)));
	}

	@Test
	public void distinguishesDifferentAmountsAndByteRepresentations() {
		String fingerprint = PaymentRequestFingerprint.sha256(bytes("{\"amount\":500}"));

		assertNotEquals(fingerprint, PaymentRequestFingerprint.sha256(bytes("{\"amount\":501}")));
		assertNotEquals(fingerprint, PaymentRequestFingerprint.sha256(bytes("{\"amount\": 500}")));
	}

	private static byte[] bytes(String value) {
		return value.getBytes(StandardCharsets.UTF_8);
	}
}
