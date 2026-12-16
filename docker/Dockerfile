# Build environment for the Android app.
#
# The image holds only the toolchain (JDK + Android SDK + Claude Code) and does
# not build anything by itself: start a shell and build from there. The repository is
# bind-mounted at runtime, and the entrypoint drops privileges to the UID/GID of
# the host user (HOST_UID / HOST_GID), so every file written into the mounted
# project is owned by the host user, not by root or a fixed container user.
#
# Build for linux/amd64: the aapt2 binaries that AGP downloads are x86_64 only.
# On Apple Silicon this runs under emulation. Use docker/run.sh, which passes the
# right flags.

FROM eclipse-temurin:21-jdk-jammy

ARG ANDROID_CMDLINE_TOOLS_VERSION=13114758
ARG ANDROID_PLATFORM=android-36
ARG ANDROID_BUILD_TOOLS=35.0.0

ENV ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    GRADLE_USER_HOME=/cache/gradle \
    GRADLE_OPTS="-Dorg.gradle.daemon=false" \
    LANG=C.UTF-8
ENV PATH="${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools:${PATH}"

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl unzip git gosu \
    && rm -rf /var/lib/apt/lists/*

RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" \
    && curl -fsSL -o /tmp/cmdline-tools.zip \
       "https://dl.google.com/android/repository/commandlinetools-linux-${ANDROID_CMDLINE_TOOLS_VERSION}_latest.zip" \
    && unzip -q /tmp/cmdline-tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
    && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
    && rm /tmp/cmdline-tools.zip \
    && yes | sdkmanager --licenses > /dev/null \
    && sdkmanager --install \
       "platform-tools" \
       "platforms;${ANDROID_PLATFORM}" \
       "build-tools;${ANDROID_BUILD_TOOLS}" \
    # Writable by any runtime UID, so AGP can install extra SDK packages on demand.
    && chmod -R a+rwX "${ANDROID_HOME}"

# Claude Code, installed system-wide with the native installer. The runtime user
# is not root, so updates come from rebuilding the image, not the auto-updater.
ENV DISABLE_AUTOUPDATER=1
RUN mkdir -p /opt/claude \
    && curl -fsSL https://claude.ai/install.sh | HOME=/opt/claude bash \
    && ln -s "$(readlink -f /opt/claude/.local/bin/claude)" /usr/local/bin/claude \
    && chmod -R a+rX /opt/claude \
    && claude --version

# Gradle cache lives here; mount a named volume on /cache to keep it between runs.
RUN mkdir -p /cache/gradle /home/builder && chmod 1777 /cache /cache/gradle /home/builder

COPY entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
CMD ["bash"]
