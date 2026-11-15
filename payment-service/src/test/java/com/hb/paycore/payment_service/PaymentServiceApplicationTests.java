package com.hb.paycore.payment_service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.Test;

// TestNG needs this base class to start the Spring context and inject beans.
@SpringBootTest
public class PaymentServiceApplicationTests extends AbstractTestNGSpringContextTests {

	// TestNG only runs public test methods.
	@Test
	public void contextLoads() {
	}

}