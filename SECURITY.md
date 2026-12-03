# Security policy

Teleponto asks for sensitive access — the microphone, an accessibility service and drawing over other apps — so security reports are taken seriously.

## Reporting a vulnerability

Please **do not open a public issue** for security problems. Use GitHub's private reporting instead: **Security → Report a vulnerability** on `https://github.com/rodolfostanic/voice-teleprompter-android`.

Include what you found, how to reproduce it (device, Android version, app version) and what an attacker could gain. You will get an answer within a week.

## Scope

In scope:
- the app's code in this repository;
- release APKs built from this repository;
- the build pipeline (the Gradle build, including the download of the speech library and bundled models).

Out of scope: vulnerabilities in Android itself or in third-party apps (report those to their vendors), and attacks that need a phone that is already rooted or compromised.
