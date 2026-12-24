#!/usr/bin/env bash
set -e
TYPE="${1:-patch}"
MSG="${2:-Update}"
source version.properties
if [ "$TYPE" = "major" ]; then
  VERSION_MAJOR=$((VERSION_MAJOR + 1)); VERSION_MINOR=0; VERSION_PATCH=0
elif [ "$TYPE" = "minor" ]; then
  VERSION_MINOR=$((VERSION_MINOR + 1)); VERSION_PATCH=0
else
  VERSION_PATCH=$((VERSION_PATCH + 1))
fi
cat << VEOF > version.properties
VERSION_MAJOR=$VERSION_MAJOR
VERSION_MINOR=$VERSION_MINOR
VERSION_PATCH=$VERSION_PATCH
VEOF
VER="${VERSION_MAJOR}.${VERSION_MINOR}.${VERSION_PATCH}"
git add -A
git commit -m "v${VER}: ${MSG}"
git push -u origin main
echo "Опубликовано: v${VER}"
