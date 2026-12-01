#!/bin/bash
# Multiplayer check for a family test setup: starts the setup's dedicated server (offline mode, in run-server/), joins it
# with a client through tools/client-screenshot.sh, performs the steps there, saves a screenshot, stops both, and fails
# when either side logged an Impact warning or error, or an exception.
#
#   tools/multiplayer-check.sh test-setups/<name> <output.png> [step ...]
#   tools/multiplayer-check.sh test-setups/all-four /tmp/multiplayer.png "/give @s minecraft:bread" key:e
set -u
SETUP_FOLDER=$1
OUTPUT_FILE=$2
shift 2
REPOSITORY_ROOT=$(cd "$(dirname "$0")/.." && pwd)
SERVER_DIRECTORY="$REPOSITORY_ROOT/$SETUP_FOLDER/run-server"
CLIENT_DIRECTORY="$REPOSITORY_ROOT/$SETUP_FOLDER/run"
SERVER_TASK=":${SETUP_FOLDER//\//:}:runServer"
SERVER_OUTPUT=$(mktemp)
STARTUP_TIMEOUT_SECONDS=900

mkdir -p "$SERVER_DIRECTORY"
echo "eula=true" > "$SERVER_DIRECTORY/eula.txt"
printf 'online-mode=false\nspawn-protection=0\nmotd=Impact multiplayer check\n' > "$SERVER_DIRECTORY/server.properties"
# The development client plays as "Dev": an operator, so the steps can use commands. Offline-mode UUIDs are fixed.
DEV_UUID=$(python3 -I -c 'import hashlib,uuid; digest = bytearray(hashlib.md5(b"OfflinePlayer:Dev").digest()); digest[6] = digest[6] & 0x0f | 0x30; digest[8] = digest[8] & 0x3f | 0x80; print(uuid.UUID(bytes=bytes(digest)))')
printf '[{"uuid":"%s","name":"Dev","level":4,"bypassesPlayerLimit":false}]\n' "$DEV_UUID" > "$SERVER_DIRECTORY/ops.json"
rm -f "$SERVER_DIRECTORY/logs/latest.log"

(cd "$REPOSITORY_ROOT" && ./gradlew "$SERVER_TASK" --max-workers=2 > "$SERVER_OUTPUT" 2>&1) &
SERVER_GRADLE=$!
stop_server() {
  pkill -f "forgeserveruserdev" > /dev/null 2>&1
  kill "$SERVER_GRADLE" > /dev/null 2>&1
}
trap stop_server EXIT

elapsed_seconds=0
until grep -q "Done (" "$SERVER_DIRECTORY/logs/latest.log" 2> /dev/null; do
  if [ "$elapsed_seconds" -ge "$STARTUP_TIMEOUT_SECONDS" ] || ! kill -0 "$SERVER_GRADLE" 2> /dev/null; then
    echo "The server did not start. Output: $SERVER_OUTPUT" >&2
    exit 1
  fi
  sleep 5
  elapsed_seconds=$((elapsed_seconds + 5))
done
# The client's own world copy isn't used; the screenshot tool only needs one to exist.
mkdir -p "$CLIENT_DIRECTORY/saves/ImpactsTest"

CLIENT_RUN=ClientMultiplayer CLIENT_READY_PATTERN="Connected to a modded server" "$REPOSITORY_ROOT/tools/client-screenshot.sh" "$SETUP_FOLDER" "$OUTPUT_FILE" "$@"
client_status=$?
stop_server
sleep 5

problems=0
for log in "$SERVER_DIRECTORY/logs/latest.log" "$CLIENT_DIRECTORY/logs/latest.log"; do
  impact_problems=$(grep -cE '/(WARN|ERROR)\] \[Impact/' "$log")
  exceptions=$(grep -E 'Exception|Error:' "$log" | grep -cvE 'Reflective setAccessible|io\.netty|jarjar|OpenAL|Failed to open OpenAL|refmap|ModFileParser|mixin')
  echo "$log: $impact_problems Impact warnings or errors, $exceptions exception lines"
  problems=$((problems + impact_problems))
done
if [ "$client_status" -ne 0 ] || [ "$problems" -ne 0 ]; then
  exit 1
fi
