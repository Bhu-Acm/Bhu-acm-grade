#!/bin/sh

set -eu

WRAPPER_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)/.mvn/wrapper"
MAVEN_VERSION="3.9.9"
MAVEN_HOME_DIR="${WRAPPER_DIR}/apache-maven-${MAVEN_VERSION}"
MAVEN_ARCHIVE="${WRAPPER_DIR}/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
MAVEN_URL="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"

if [ ! -x "${MAVEN_HOME_DIR}/bin/mvn" ]; then
  mkdir -p "${WRAPPER_DIR}"
  if [ ! -f "${MAVEN_ARCHIVE}" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fsSL "${MAVEN_URL}" -o "${MAVEN_ARCHIVE}"
    else
      wget -qO "${MAVEN_ARCHIVE}" "${MAVEN_URL}"
    fi
  fi
  tar -xzf "${MAVEN_ARCHIVE}" -C "${WRAPPER_DIR}"
fi

exec "${MAVEN_HOME_DIR}/bin/mvn" "$@"

