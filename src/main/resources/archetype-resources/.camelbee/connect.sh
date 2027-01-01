#!/bin/sh
# Starts this service with the CamelBee debugger open for an AI agent. Used by the cb-connect skill.
#   --test-messages      also lets the agent send test messages to the routes
#   --no-test-messages   takes that away again
#
# The token and the password are made once and kept in agent.env, next to this file. Git ignores it.

cd "$(dirname "$0")/.." || exit 1
file=.camelbee/agent.env
random() { od -An -N"$1" -tx1 /dev/urandom | tr -d ' \n'; }

if [ ! -s "$file" ]; then
  (
    umask 077
    cat > "$file" <<END
CAMELBEE_MCP_ENABLED=true
CAMELBEE_MCP_TOKEN=$(random 24)
CAMELBEE_MCP_TRIGGER_ENABLED=false
CAMELBEE_CODE_ENABLED=true
CAMELBEE_AUTH_ENABLED=true
CAMELBEE_USERNAME=camelbee
CAMELBEE_PASSWORD=$(random 6)
END
  )
fi
case $1 in
  --test-messages) allowed=true ;;
  --no-test-messages) allowed=false ;;
  '') allowed= ;;
  *) echo "Unknown option $1" >&2; exit 2 ;;
esac
if [ -n "$allowed" ]; then
  changed=$(sed "s/^CAMELBEE_MCP_TRIGGER_ENABLED=.*/CAMELBEE_MCP_TRIGGER_ENABLED=$allowed/" "$file") || exit 1
  printf '%s\n' "$changed" > "$file"
fi

set -a
. "./$file"
set +a
# OpenCode can only read a file with nothing else in it
(umask 077; printf '%s' "$CAMELBEE_MCP_TOKEN" > .camelbee/token)
docker compose up -d --build || exit 1

url=http://localhost:8080/camelbee
tries=0
until curl -sf -m 5 -o /dev/null "$url/index.html"; do
  tries=$((tries + 1))
  if [ "$tries" -ge 90 ]; then
    echo "The service does not answer at $url. Look at: docker compose logs" >&2
    exit 1
  fi
  sleep 2
done

# without printing the token
status=$(printf 'header = "Authorization: Bearer %s"\n' "$CAMELBEE_MCP_TOKEN" |
  curl -s -m 10 -o /dev/null -w '%{http_code}' -K - -H 'Content-Type: application/json' \
    -d '{"jsonrpc":"2.0","id":1,"method":"ping"}' "$url/mcp")
if [ "$status" != 200 ]; then
  echo "The debugger refused the agent (HTTP $status). Is another service running on port 8080?" >&2
  exit 1
fi
echo "Ready. Open $url/index.html"
echo "Username: $CAMELBEE_USERNAME"
echo "Password: $CAMELBEE_PASSWORD"
echo "Test messages by the agent: $CAMELBEE_MCP_TRIGGER_ENABLED"
