package com.example.demo;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class DemoApplicationTests {

	@Test
	void Number() {
		int num1 = 10;
		int num2 = 20;
		int result = num1+num2;

        int expected = 30;
		assertThat(result).isEqualTo(expected);
	}
}

