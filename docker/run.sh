#!/usr/bin/env bash
# Builds the Android build image and starts a container with this repository mounted.
#
#   android/docker/run.sh                          # interactive shell in android/
#   android/docker/run.sh ./gradlew :app:assembleDebug
#   android/docker/run.sh claude                   # Claude Code in the container
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

IMAGE="${IMAGE:-keepasssvault-environment}"
PLATFORM="${PLATFORM:-linux/amd64}"
GRADLE_CACHE_VOLUME="${GRADLE_CACHE_VOLUME:-keepassvault-gradle-cache}"
# Container home: keeps Claude Code's login and settings (~/.claude, ~/.claude.json).
HOME_VOLUME="${HOME_VOLUME:-keepassvault-home}"

docker build --platform "${PLATFORM}" -t "${IMAGE}" "${SCRIPT_DIR}"

tty_flags=()
if [ -t 0 ] && [ -t 1 ]; then
    tty_flags=(-it)
fi

# The whole repository is mounted (:backend-api reads the protobuf schema from
# backend/api), at the same absolute path as on the host: Gradle build outputs
# record absolute paths, so this keeps build/ dirs shared with host builds valid.
docker run --rm ${tty_flags[@]+"${tty_flags[@]}"} \
    --platform "${PLATFORM}" \
    -e HOST_UID="$(id -u)" \
    -e HOST_GID="$(id -g)" \
    -v "${REPO_ROOT}:${REPO_ROOT}" \
    -v "${GRADLE_CACHE_VOLUME}:/cache" \
    -v "${HOME_VOLUME}:/home/builder" \
    -w "${REPO_ROOT}/" \
    "${IMAGE}" "$@"
