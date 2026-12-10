package com.snhu.sslserver;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class SslServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SslServerApplication.class, args);
	}

}

@RestController
class ServerController {

	// SHA-256 has no known collisions, unlike MD5 and SHA-1.
	static final String ALGORITHM = "SHA-256";
	static final String DATA = "Hello Felipe Sanchez Giraldo Check Sum!";

	// Returns the data string, the algorithm name and the checksum. The data is a fixed
	// string, so no user input reaches the response.
	@GetMapping(value = "/hash", produces = "text/html;charset=UTF-8")
	public String myHash() {
		String checksum;
		try {
			checksum = checksum(DATA);
		} catch (NoSuchAlgorithmException e) {
			return "<p>The checksum could not be generated.</p>";
		}
		return "<p>data: " + DATA
				+ "</p><p>Name of Cipher Algorithm Used: " + ALGORITHM
				+ "</p><p>Checksum Value: " + checksum + "</p>";
	}

	static String checksum(String data) throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance(ALGORITHM);
		return bytesToHex(md.digest(data.getBytes(StandardCharsets.UTF_8)));
	}

	// Converts the hash bytes to a lowercase hexadecimal string.
	static String bytesToHex(byte[] hash) {
		StringBuilder hex = new StringBuilder(2 * hash.length);
		for (byte b : hash) {
			hex.append(String.format("%02x", b));
		}
		return hex.toString();
	}
}
