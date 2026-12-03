# AI log

## 2026-12-03: Mac/Linux command that failed on Windows
- **What I asked:** how to test the Gemini embedding endpoint
- **What the tool gave:** a curl command using `export` and `\` line breaks
- **How I caught it:** PowerShell rejected it with "export is not recognized"
- **Fix / lesson:** switched to `Invoke-RestMethod`; check which shell a command is written for

## 2026-12-03: Exposed API key
- **What happened:** I pasted my key into a chat while debugging
- **Fix / lesson:** deleted it in AI Studio and created a new one; keys go only in environment variables