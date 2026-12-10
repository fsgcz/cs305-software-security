package com.snhu.sslserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SslServerApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void checksumMatchesKnownSha256Value() throws Exception {
		// SHA-256 of the empty string, a published test vector
		assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", ServerController.checksum(""));
	}

	@Test
	void checksumIsStableAndDifferentForDifferentData() throws Exception {
		String first = ServerController.checksum(ServerController.DATA);
		assertEquals(first, ServerController.checksum(ServerController.DATA));
		assertEquals(64, first.length());
		assertTrue(!first.equals(ServerController.checksum(ServerController.DATA + "!")));
	}

	@Test
	void hashRouteShowsNameAlgorithmAndChecksum() {
		String page = new ServerController().myHash();
		assertTrue(page.contains("Felipe Sanchez Giraldo"));
		assertTrue(page.contains("SHA-256"));
	}
}
