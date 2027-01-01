#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
name: cb-connect
description: Starts this microservice with the CamelBee debugger open for you, the AI agent, so that the developer can chat with you from the CamelBee UI, get a tutorial of the service, do a guided review, or let you find an error. Use it when they ask to connect to CamelBee, or for a tutorial or guided review and the camelbee-debugger tools are not available.
argument-hint: [tutorial | review]
---

${symbol_pound} CamelBee Connect: ${symbol_dollar}ARGUMENTS

Connect yourself to the CamelBee debugger of this microservice. Only for this computer: development and test.

${symbol_pound}${symbol_pound} Step 1 — Say what will happen, and ask one question

Tell the developer in a few words: the service and its containers start with Docker, and what you read in the debugger goes to
the company behind your AI model, so they should use test data.

Then ask whether you may send **test messages** to the routes, for example to make an error happen again. What a route does really
happens, but here it only reaches the containers of `docker-compose.yml`. Without an answer, the answer is no.

${symbol_pound}${symbol_pound} Step 2 — Build and start

```bash
sh mvnw clean package -DskipTests
sh .camelbee/connect.sh
```

Add `--test-messages` to the second command when they said yes, and `--no-test-messages` when they said no.

The script makes a token and a password once, starts `docker compose`, waits until the service answers, and prints the login of the
UI. The token stays in `.camelbee/`, in files that Git ignores. **Do not print or read `agent.env` and `token`**, and never commit them.

When it fails, look at `docker compose logs` and fix the cause. Do not switch off the login.

${symbol_pound}${symbol_pound} Step 3 — Connect

Check whether you have the tool `get_overview` of the MCP server `camelbee-debugger`.

- **You have it:** call it once to see that it works.
- **You don't:** the service was not running when this session started. You cannot connect yourself. Tell the developer what to
  do in the program you run in:

| Program | What the developer does |
|---|---|
| Claude Code | Type `/mcp`, choose `camelbee-debugger`, then **Reconnect**. Not in the list? Start `claude` again in this folder and approve it. |
| OpenCode | Start `opencode` again in this folder: it reads the token when it starts. |
| Codex | Start `codex` again in this folder, and trust the folder when it asks. |
| Cursor | Quit Cursor. In a terminal in this folder: `set -a; . .camelbee/agent.env; set +a; cursor .` Then switch `camelbee-debugger` on in the MCP settings. |
| Another one | Add an MCP server of type HTTP, `http://localhost:8080/camelbee/mcp`, with the header `Authorization: Bearer` and the token from `.camelbee/token`. The developer does this, not you. |

After a restart they can ask you to go on with this step; the service keeps running.

${symbol_pound}${symbol_pound} Step 4 — Hand over

Give the developer the address, username and password that the script printed, and say what they can do there:

- **Chat:** ask you anything from the UI.
- **Tutorial:** you explain the service step by step.
- **Review:** you lead them through the last review of the code.

With the argument `tutorial` or `review`, go on with that once you are connected: read the routes, the source and the design
documents in this project, then use `start_tutorial` or `start_review`.

${symbol_pound}${symbol_pound}${symbol_pound} The tutorial: how this service is tested

After the service itself, add these steps. Read the tests of **this** project, and if the file exists
`.claude/rules/test-patterns.md`, chapter "Mocking strategy per level". Take the examples from the tests, and leave out a kind
of test that the project does not have.

| Step | Explain | Show in `code` |
|---|---|---|
| Unit tests | The routes run without Docker. `AdviceWith` finds each backend endpoint by its id and replaces it with a mock, so the test sees what would be sent | `weaveById(...).replace()` from a `Central...RouteUnitTest` |
| Integration tests | The routes run for real, against backends in containers. A mock is added **at the end** of each producer route: did the message come through, and with what. Test routes then read from the backend itself what really arrived. A mock at the start of the error route shows that an error was handled | `weaveAddLast()` from a `...IntegrationTest` |
| Black-box tests | The service runs in a container of its own, so the test has no Camel context and no mocks. It calls the service like a client does, and looks in the backends with their Java libraries | A check with `DataVerifier` or `MessageVerifier`, when this project has one |
| What is not tested | Compare the routes, the error cases and the login with the tests, and name what you found no test for. Say that you may have missed something | |

Two or three sentences for each step. Give the details when they ask for them in the chat: open the test with `show_in_ui` and
explain that one. Say what a test proves and what it does not: a unit test does not show that a backend accepts the message.

Then make sure that you hear them:

- **Claude Code:** you are woken up when they write, so do not call `wait_for_ui_questions`.
- **Every other program:** call `wait_for_ui_questions`, answer with `answer_ui_question`, and call it again, until it says that you
  can stop. Tell the developer that they can say "listen to CamelBee" to start this again.

To stop: `docker compose down`.
