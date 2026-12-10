# CS 305 Software Security: secure refactor of a Spring Boot web service

Coursework from CS 305 Software Security at Southern New Hampshire University (October 2026).

The client in the course scenario, Artemis Financial (a fictional financial planning company), needed its web application to prove that files were not changed in transit and to talk over HTTPS instead of plain HTTP. I assessed the code for security problems and then refactored it.

## What is in this repository

| Path | What it shows |
| --- | --- |
| `src/main/java/com/snhu/sslserver/SslServerApplication.java` | A `/hash` route that returns a SHA-256 checksum of a fixed data string, built with the JDK `MessageDigest` class |
| `src/test/java/com/snhu/sslserver/SslServerApplicationTests.java` | JUnit tests, including the published SHA-256 test vector for the empty string |
| `src/main/resources/application.properties` | HTTPS on port 8443, only TLS 1.2 and 1.3, keystore password read from an environment variable, no stack traces sent to clients |
| `pom.xml` | OWASP Dependency-Check in the build, and an unused dependency removed |
| `CS305_Practices_for_Secure_Software_Report.pdf` | The full report for the client: algorithm choice, certificate, deployment, testing and scan results |

## Results

- OpenSSL confirmed TLS 1.3 with `TLS_AES_256_GCM_SHA384` and a verified host name.
- The checksum matched an independent `sha256sum` run.
- All 4 unit tests pass.
- OWASP Dependency-Check: the refactor added no new libraries and no new findings. Findings went from 292 to 286 because I removed the unused `spring-boot-starter-data-rest` dependency.

## Run it yourself

The keystore is not in this repository, because a private key should never be committed. Unlike the course version, this copy also has no default password in `application.properties`. Create your own self signed keystore (the project targets Java 8):

```
keytool -genkeypair -alias selfsigned -keyalg RSA -keysize 2048 -validity 365 -storetype PKCS12 -keystore src/main/resources/keystore.p12 -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1"
```

Set the password you chose and start the server:

```
export SSL_KEYSTORE_PASSWORD='your-password'
sh mvnw spring-boot:run
```

On Windows PowerShell use `$env:SSL_KEYSTORE_PASSWORD = 'your-password'` and `.\mvnw.cmd spring-boot:run`.

Then open https://localhost:8443/hash. The browser warns about the certificate because it is self signed, but the connection is still encrypted.

Run the tests with `sh mvnw test` and the dependency scan with `sh mvnw dependency-check:check`.

## Reflection

### Client and software requirements

Artemis Financial builds individual financial plans for its customers, including savings, retirement, investments and insurance. The company wanted to modernize its software and protect client data and financial information. In Project One I assessed the security of its web application. In Project Two I refactored the code so the application verifies data with a checksum and communicates over HTTPS instead of plain HTTP.

### What I did well and why secure coding matters

I found the problems by reading every file by hand and then confirming them with a dependency scan, so I was not relying on one method. Hard coded database credentials, a missing login, no input checks and an unencrypted connection were the most important ones. It is important to code securely because the code is the first line of defense for customer data, and a flaw is much cheaper to fix while writing it than after a breach. For a company, software security protects customer trust, helps meet laws like the FTC Safeguards Rule, and avoids fines, lawsuits and lost clients, so it is part of the company's overall well-being.

### What was challenging or helpful

The dependency check was the most helpful part, because one scan showed hundreds of known vulnerabilities that I would never find by reading my own code. It was also the most challenging, because most of the results were repeated across several jars or did not apply to the application, so I had to learn to read the report and tell real risks from false positives.

### How I added layers of security

I added one layer at a time and tested after each one: a self signed certificate made with the Java keytool, HTTPS with only TLS 1.2 and 1.3, a SHA-256 checksum route, unit tests, and a dependency check at the end. I also read the keystore password from an environment variable and removed an unused dependency to reduce the attack surface. In the future I would use the vulnerability assessment process flow (architecture review, then the seven areas, then manual review), OWASP Dependency-Check, and a threat model, and I would choose mitigations based on how severe and how likely each problem is.

### How I checked that the code was functional and secure

I ran the application and compared the checksum with an independent tool (`sha256sum`), wrote unit tests that check a known SHA-256 value, and checked the TLS connection with OpenSSL, which showed TLS 1.3 with AES-256-GCM. After refactoring I scanned both the original code base and my refactored project with the dependency check. My changes added no new libraries, and the scan showed no new vulnerabilities.

### Resources, tools and practices I can reuse

OWASP Dependency-Check with Maven, the Java keytool, the Java MessageDigest class, the OWASP Secure Coding Practices guide, NIST standards for algorithms (FIPS 180-4 and FIPS 197), OpenSSL for testing TLS, and writing unit tests for security related code. The habit of testing after every change was the most useful practice.

### What I can show employers

This project shows that I can assess an application for security problems, explain them to a client, and fix them in code. It includes a justified choice of algorithms (SHA-256, AES-256-GCM and TLS 1.3), a working HTTPS setup, a checksum verification, tests, and a dependency scan with an honest explanation of the remaining findings.
