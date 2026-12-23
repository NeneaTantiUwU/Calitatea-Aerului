#!/usr/bin/env bash
# Verifică aplicația publicată. Folosire: scripts/smoke.sh https://adresa
set -u
url="${1:?Folosire: scripts/smoke.sh https://adresa}"
failed=0

report() { # nume, valoarea primită, valoarea așteptată
  if [ "$2" = "$3" ]; then
    echo "ok      $1"
  else
    echo "EROARE  $1: $2, așteptat $3"
    failed=1
  fi
}

status() { curl -s -o /dev/null -m 15 -w '%{http_code}' "$1"; }

report "serverul și baza de date" "$(status "$url/health")" 200
report "pagina de login" "$(status "$url/login")" 200
report "administrarea cere login" "$(status "$url/admin")" 302

secure=$(curl -s -m 15 -D - -o /dev/null "$url/login" | grep -i '^set-cookie: JSESSIONID' | grep -ci '; *secure')
report "cookie-ul merge doar prin HTTPS" "$secure" 1

# Senzorii trimit la câteva minute, deci peste 30 de minute înseamnă că s-a oprit colectarea.
fresh=$(curl -s -m 15 "$url/api/sensors" | python3 -c '
import json, sys
from datetime import datetime, timezone
try:
    times = [m["measuredAt"] for s in json.load(sys.stdin) if s["kind"] == "measured" for m in s["latest"]]
    age = datetime.now(timezone.utc) - datetime.fromisoformat(max(times).replace("Z", "+00:00"))
    minutes = int(age.total_seconds() // 60)
    print("da" if minutes <= 30 else f"au {minutes} minute")
except Exception:
    print("nu pot citi datele")')
report "datele de la senzori sunt recente" "$fresh" da

exit "$failed"
