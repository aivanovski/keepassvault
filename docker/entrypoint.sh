#!/usr/bin/env bash
# Runs as root, prepares the container for the host user, then runs the command
# as HOST_UID:HOST_GID so files in the mounted project keep the host owner.
set -euo pipefail

HOST_UID="${HOST_UID:-1000}"
HOST_GID="${HOST_GID:-1000}"

if [ "$(id -u)" != "0" ]; then
    # Started with --user: nothing to set up, run as is.
    export HOME="${HOME:-/home/builder}"
    exec "$@"
fi

# Give the UID/GID a name, so tools that look up the current user work.
if ! getent group "${HOST_GID}" > /dev/null; then
    groupadd -g "${HOST_GID}" builder
fi
if ! getent passwd "${HOST_UID}" > /dev/null; then
    useradd -u "${HOST_UID}" -g "${HOST_GID}" -d /home/builder -M -s /bin/bash builder
fi

export HOME=/home/builder
# The home volume (Claude Code login and settings) may come from a run with another UID.
if [ "$(stat -c '%u' "${HOME}")" != "${HOST_UID}" ]; then
    chown -R "${HOST_UID}:${HOST_GID}" "${HOME}"
fi

# The Gradle cache volume may come from a run with another UID.
if [ "$(stat -c '%u' "${GRADLE_USER_HOME}")" != "${HOST_UID}" ]; then
    chown -R "${HOST_UID}:${HOST_GID}" "${GRADLE_USER_HOME}"
fi

# local.properties (in the working directory, android/) written by the host IDE points sdk.dir at a host path,
# which wins over ANDROID_HOME. Link that path to the container SDK instead of
# editing the user's file.
LOCAL_PROPERTIES="${PWD}/local.properties"
if [ -f "${LOCAL_PROPERTIES}" ]; then
    sdk_dir="$(sed -n 's/^sdk\.dir=//p' "${LOCAL_PROPERTIES}" | tail -n 1 | tr -d '\r')"
    if [ -n "${sdk_dir}" ] && [ ! -e "${sdk_dir}" ]; then
        mkdir -p "$(dirname "${sdk_dir}")"
        ln -s "${ANDROID_HOME}" "${sdk_dir}"
    fi
fi

exec gosu "${HOST_UID}:${HOST_GID}" "$@"
