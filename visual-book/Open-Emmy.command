#!/bin/bash
set -e
cd "$(dirname "$0")"
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"
if ! command -v clojure >/dev/null || ! command -v java >/dev/null; then
  echo '需要 Clojure CLI 和 JDK 17 或更新版本.'
  exit 1
fi
url="http://127.0.0.1:${1:-7781}/"
if curl -fsS --max-time 2 "$url" 2>/dev/null | grep -q 'emmy_course/e01'; then
  open "$url"
  exit 0
fi
(
  for i in {1..120}; do
    if curl -fsS --max-time 2 "$url" 2>/dev/null | grep -q 'emmy_course/e01'; then
      open "$url"
      break
    fi
    sleep 1
  done
) &
exec clojure -M:emmy "$@"
