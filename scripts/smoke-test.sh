#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [ -f .env ]; then
  set -a
  # shellcheck disable=SC1091
  . ./.env
  set +a
fi

MYSQL_PASS="${MYSQL_ROOT_PASSWORD:-welcome1}"
MYSQL_DB="${MYSQL_DATABASE:-loan}"
SERVICES=(mysql rabbitmq rest verification processor queue-reader portal)
COOKIE_JAR="$(mktemp -t loan-cookie.XXXXXX)"
trap 'rm -f "$COOKIE_JAR"' EXIT

PASS_COUNT=0
FAIL_COUNT=0
declare -a RESULTS

record() {
  local status="$1"
  local label="$2"
  if [ "$status" = "PASS" ]; then
    PASS_COUNT=$((PASS_COUNT + 1))
    echo "[PASS] $label"
  else
    FAIL_COUNT=$((FAIL_COUNT + 1))
    echo "[FAIL] $label"
  fi
  RESULTS+=("$status  $label")
}

mysql_q() {
  docker compose exec -T -e MYSQL_PWD="$MYSQL_PASS" mysql mysql -uroot -N -B "$MYSQL_DB" -e "$1"
}

wait_healthy() {
  local deadline=$(( $(date +%s) + 120 ))
  while true; do
    local pending=0
    for svc in "${SERVICES[@]}"; do
      local cid
      cid=$(docker compose ps -q "$svc" 2>/dev/null || true)
      if [ -z "$cid" ]; then
        pending=$((pending + 1))
        continue
      fi
      local state
      state=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$cid" 2>/dev/null || echo "missing")
      if [ "$state" != "healthy" ] && [ "$state" != "running" ]; then
        pending=$((pending + 1))
      fi
      if [ "$state" = "unhealthy" ]; then
        echo "service $svc is unhealthy"
        return 1
      fi
    done
    if [ "$pending" -eq 0 ]; then
      return 0
    fi
    if [ "$(date +%s)" -ge "$deadline" ]; then
      echo "timeout waiting for services to be healthy"
      docker compose ps
      return 1
    fi
    sleep 3
  done
}

echo "==> waiting for stack to report healthy"
if wait_healthy; then
  record PASS "all services healthy"
else
  record FAIL "all services healthy"
fi

echo
echo "==> happy path: customer 1 (Garth Lara, Platinum, 798)"

login_body=$(curl -s -o /tmp/loan-rest-login.json -w '%{http_code}' \
  -X POST -H 'Content-Type: application/x-www-form-urlencoded' \
  --data 'name=Garth%20Lara&passcode=demo' \
  http://localhost:8081/api/login)
if [ "$login_body" = "200" ] && grep -q '"id":1' /tmp/loan-rest-login.json; then
  record PASS "rest /api/login returns customer id=1"
else
  echo "  http=$login_body body=$(cat /tmp/loan-rest-login.json)"
  record FAIL "rest /api/login returns customer id=1"
fi

portal_login_code=$(curl -s -o /dev/null -w '%{http_code}' \
  -X POST -H 'Content-Type: application/x-www-form-urlencoded' \
  --cookie-jar "$COOKIE_JAR" --cookie "$COOKIE_JAR" \
  --data 'name=Garth%20Lara&passcode=demo' \
  http://localhost:8080/login)
if [ "$portal_login_code" = "302" ]; then
  record PASS "portal /login redirects to /apply"
else
  echo "  http=$portal_login_code"
  record FAIL "portal /login redirects to /apply"
fi

apply_body=$(curl -s --cookie-jar "$COOKIE_JAR" --cookie "$COOKIE_JAR" \
  -X POST --data 'amount=10000&loanType=PERSONAL' \
  http://localhost:8080/apply)
if echo "$apply_body" | grep -q "Application received"; then
  record PASS "portal /apply returns result page"
else
  echo "  body excerpt: $(echo "$apply_body" | head -c 200)"
  record FAIL "portal /apply returns result page"
fi

happy_app_id=$(echo "$apply_body" | sed -n 's:.*<dd[^>]*>\([0-9a-fA-F-]\{36\}\)</dd>.*:\1:p' | head -n1 || true)
if [ -n "$happy_app_id" ]; then
  record PASS "captured happy-path applicationId=$happy_app_id"
else
  record FAIL "captured happy-path applicationId"
fi

echo "==> waiting for verification worker to insert CC row for customer 1"
deadline=$(( $(date +%s) + 30 ))
cc_seen=0
while [ "$(date +%s)" -lt "$deadline" ]; do
  rows=$(mysql_q "SELECT applicationid FROM applications WHERE customerid=1 AND applicationstatus='CC';" || true)
  if [ -n "$rows" ]; then
    cc_seen=1
    break
  fi
  sleep 1
done
if [ "$cc_seen" = "1" ]; then
  record PASS "verification persisted application as CC"
else
  record FAIL "verification persisted application as CC"
fi

echo "==> POST /credit-check"
cc_body=$(curl -s -X POST http://localhost:8082/credit-check)
cc_approved=$(echo "$cc_body" | sed -n 's/.*"approved":\([0-9]*\).*/\1/p')
if [ -n "$cc_approved" ] && [ "$cc_approved" -ge 1 ]; then
  record PASS "credit-check approved >= 1 (got $cc_approved)"
else
  echo "  body=$cc_body"
  record FAIL "credit-check approved >= 1"
fi

uw_count=$(mysql_q "SELECT COUNT(*) FROM applications WHERE customerid=1 AND applicationstatus='UW';" || echo 0)
if [ "${uw_count:-0}" -ge 1 ]; then
  record PASS "happy-path row promoted to UW"
else
  record FAIL "happy-path row promoted to UW"
fi

echo "==> POST /underwrite"
uw_body=$(curl -s -X POST http://localhost:8082/underwrite)
uw_published=$(echo "$uw_body" | sed -n 's/.*"published":\([0-9]*\).*/\1/p')
if [ -n "$uw_published" ] && [ "$uw_published" -ge 1 ]; then
  record PASS "underwrite published >= 1 (got $uw_published)"
else
  echo "  body=$uw_body"
  record FAIL "underwrite published >= 1"
fi

uw_remaining=$(mysql_q "SELECT COUNT(*) FROM applications WHERE applicationstatus='UW';" || echo 0)
if [ "${uw_remaining:-0}" = "0" ]; then
  record PASS "no UW rows remain after underwrite"
else
  record FAIL "no UW rows remain after underwrite"
fi

echo "==> waiting for queue-reader to log approval id=$happy_app_id"
deadline=$(( $(date +%s) + 15 ))
qr_seen=0
while [ "$(date +%s)" -lt "$deadline" ]; do
  if [ -n "$happy_app_id" ] && docker compose logs queue-reader 2>&1 | grep -q "approved by Ant Capital id=$happy_app_id"; then
    qr_seen=1
    break
  fi
  sleep 1
done
if [ "$qr_seen" = "1" ]; then
  record PASS "queue-reader logged approved id=$happy_app_id"
else
  record FAIL "queue-reader logged approved id=$happy_app_id"
fi

echo
echo "==> rejection path: customer 91 (Mark Trujillo, Silver, 618)"

REJ_COOKIE="$(mktemp -t loan-cookie-rej.XXXXXX)"
trap 'rm -f "$COOKIE_JAR" "$REJ_COOKIE"' EXIT

rej_login_code=$(curl -s -o /dev/null -w '%{http_code}' \
  -X POST -H 'Content-Type: application/x-www-form-urlencoded' \
  --cookie-jar "$REJ_COOKIE" --cookie "$REJ_COOKIE" \
  --data 'name=Mark%20Trujillo&passcode=demo' \
  http://localhost:8080/login)
if [ "$rej_login_code" = "302" ]; then
  record PASS "portal /login (rejection customer) redirects"
else
  echo "  http=$rej_login_code"
  record FAIL "portal /login (rejection customer) redirects"
fi

rej_body=$(curl -s --cookie-jar "$REJ_COOKIE" --cookie "$REJ_COOKIE" \
  -X POST --data 'amount=2000&loanType=PERSONAL' \
  http://localhost:8080/apply)
rej_app_id=$(echo "$rej_body" | sed -n 's:.*<dd[^>]*>\([0-9a-fA-F-]\{36\}\)</dd>.*:\1:p' | head -n1 || true)
if [ -n "$rej_app_id" ]; then
  record PASS "captured rejection applicationId=$rej_app_id"
else
  record FAIL "captured rejection applicationId"
fi

echo "==> waiting for verification worker to insert CC row for customer 91"
deadline=$(( $(date +%s) + 30 ))
rej_cc_seen=0
while [ "$(date +%s)" -lt "$deadline" ]; do
  rows=$(mysql_q "SELECT applicationid FROM applications WHERE customerid=91 AND applicationstatus='CC';" || true)
  if [ -n "$rows" ]; then
    rej_cc_seen=1
    break
  fi
  sleep 1
done
if [ "$rej_cc_seen" = "1" ]; then
  record PASS "verification persisted rejection application as CC"
else
  record FAIL "verification persisted rejection application as CC"
fi

echo "==> POST /credit-check (rejection sweep)"
curl -s -X POST http://localhost:8082/credit-check >/dev/null

rej_remaining=$(mysql_q "SELECT COUNT(*) FROM applications WHERE applicationid='$rej_app_id';" || echo 1)
if [ "${rej_remaining:-1}" = "0" ]; then
  record PASS "rejection row removed by credit-check"
else
  record FAIL "rejection row removed by credit-check"
fi

sleep 2
if [ -n "$rej_app_id" ] && docker compose logs queue-reader 2>&1 | grep -q "approved by Ant Capital id=$rej_app_id"; then
  record FAIL "queue-reader did NOT log rejection id"
else
  record PASS "queue-reader did NOT log rejection id"
fi

echo
echo "============================================================"
echo "smoke-test summary: $PASS_COUNT passed, $FAIL_COUNT failed"
for line in "${RESULTS[@]}"; do
  echo "  $line"
done
echo "============================================================"

if [ "$FAIL_COUNT" -gt 0 ]; then
  echo "RESULT: FAIL"
  exit 1
fi
echo "RESULT: PASS"
