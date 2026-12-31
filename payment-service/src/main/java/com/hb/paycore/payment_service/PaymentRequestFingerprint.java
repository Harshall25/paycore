package com.hb.paycore.payment_service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

final class PaymentRequestFingerprint {

	private PaymentRequestFingerprint() {
	}

	/**
	 * Returns the SHA-256 digest of the exact request body bytes as lowercase hex.
	 */
	static String sha256(byte[] requestBody) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(requestBody));
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 is required for payment request fingerprints", ex);
		}
	}
}
