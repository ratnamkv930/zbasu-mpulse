package com.mpulse.assignment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ZbasuMpulseApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void mainMethodRuns() {
		ZbasuMpulseApplication.main(new String[] {"--server.port=0"});
	}
}
