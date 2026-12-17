# AI log

## 2026-12-03: Mac/Linux command that failed on Windows
- **What I asked:** how to test the Gemini embedding endpoint
- **What the tool gave:** a curl command using `export` and `\` line breaks
- **How I caught it:** PowerShell rejected it with "export is not recognized"
- **Fix / lesson:** switched to `Invoke-RestMethod`; check which shell a command is written for

## 2026-12-03: Exposed API key
- **What happened:** I pasted my key into a chat while debugging
- **Fix / lesson:** deleted it in AI Studio and created a new one; keys go only in environment variables

## 2026-12-03: Seven compile errors caused by one wrong file type
- **What I asked:** for the Day 3 code (EmbeddingClient interface, Gemini client, ingestion service)
- **What the tool gave:** correct Java code for an `interface`, but the steps said only "create `EmbeddingClient.java`" and didn't say to pick "Interface" in IntelliJ's New Java Class dialog
- **What happened:** the dialog's default is "Class", so the file was created as `public class EmbeddingClient`. `mvnw spring-boot:run` failed with 7 errors ("missing method body", "interface expected here", "is not public")
- **How I caught it:** read the compiler output and noticed all 7 errors pointed back to `EmbeddingClient`, so there was probably one root cause
- **Fix / lesson:** changed `class` to `interface`; `clean compile` then succeeded. Lessons: read the first errors and look for a single cause; check the generated file's first line against the code I was given; compile before running


## 2026-12-16: Test file created in the main source folder
- **What I asked:** for the Day 4 retrieval code and its unit test
- **What happened:** the test file was created under `src/main/java` instead of `src/test/java`, so `mvnw` failed with 44 "package org.junit does not exist" errors
- **How I caught it:** the error paths all contained `src/main/java/.../RetrievalServiceTest.java`
- **Fix / lesson:** moved the file to `src/test/java`. Test code belongs in the test folder because Maven only provides the test libraries there. When many errors say a library doesn't exist, check the file's location first