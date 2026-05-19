#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
STUDENT_EMAIL="${STUDENT_EMAIL:-student.smoke@test.edutech.local}"
STUDENT_PASSWORD="${STUDENT_PASSWORD:-TestPass123!}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin.smoke@test.edutech.local}"
ADMIN_PASSWORD="${ADMIN_PASSWORD:-AdminPass123!}"

pass() { echo "[PASS] $1"; }
fail() { echo "[FAIL] $1"; exit 1; }

http_code() {
  curl -s -o /tmp/edutech_body.json -w "%{http_code}" "$@"
}

echo "=== EduTech API smoke test (gateway: $BASE_URL) ==="

# 1. Register student
REGISTER_CODE=$(http_code -X POST "$BASE_URL/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$STUDENT_EMAIL\",\"password\":\"$STUDENT_PASSWORD\",\"fullName\":\"Smoke Student\",\"role\":\"STUDENT\"}")
if [[ "$REGISTER_CODE" == "200" || "$REGISTER_CODE" == "201" || "$REGISTER_CODE" == "409" ]]; then
  pass "Register student ($REGISTER_CODE)"
else
  fail "Register student expected 200/201/409 got $REGISTER_CODE: $(cat /tmp/edutech_body.json)"
fi

# 2. Login student
LOGIN_CODE=$(http_code -X POST "$BASE_URL/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$STUDENT_EMAIL\",\"password\":\"$STUDENT_PASSWORD\",\"deviceId\":\"smoke-device\"}")
[[ "$LOGIN_CODE" == "200" ]] || fail "Login student got $LOGIN_CODE: $(cat /tmp/edutech_body.json)"
ACCESS_TOKEN=$(python -c "import json; print(json.load(open('/tmp/edutech_body.json'))['data']['accessToken'])" 2>/dev/null \
  || ACCESS_TOKEN=$(grep -o '"accessToken":"[^"]*"' /tmp/edutech_body.json | head -1 | cut -d'"' -f4)
[[ -n "$ACCESS_TOKEN" ]] || fail "Could not parse accessToken"
pass "Login student"

# 3. GET /api/v1/students/me
ME_CODE=$(http_code -X GET "$BASE_URL/api/v1/students/me" \
  -H "Authorization: Bearer $ACCESS_TOKEN")
if [[ "$ME_CODE" == "200" ]]; then
  pass "GET /api/v1/students/me"
elif [[ "$ME_CODE" == "404" ]]; then
  echo "[WARN] /students/me returned 404 (profile may not exist yet) — continuing"
else
  fail "GET /api/v1/students/me got $ME_CODE: $(cat /tmp/edutech_body.json)"
fi

# 4. Register + login admin
ADMIN_REG=$(http_code -X POST "$BASE_URL/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\",\"fullName\":\"Smoke Admin\",\"role\":\"ADMIN\"}")
[[ "$ADMIN_REG" == "200" || "$ADMIN_REG" == "201" || "$ADMIN_REG" == "409" ]] || fail "Register admin got $ADMIN_REG"

ADMIN_LOGIN=$(http_code -X POST "$BASE_URL/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\",\"deviceId\":\"admin-device\"}")
[[ "$ADMIN_LOGIN" == "200" ]] || fail "Admin login got $ADMIN_LOGIN"
ADMIN_TOKEN=$(python -c "import json; print(json.load(open('/tmp/edutech_body.json'))['data']['accessToken'])" 2>/dev/null \
  || grep -o '"accessToken":"[^"]*"' /tmp/edutech_body.json | head -1 | cut -d'"' -f4)
pass "Admin login"

# 5. Create attendance session
TODAY=$(date +%F)
SESSION_CODE=$(http_code -X POST "$BASE_URL/api/v1/attendance/sessions" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Client-IP: 10.0.0.50" \
  -d "{\"courseId\":\"00000000-0000-0000-0000-000000000101\",\"date\":\"$TODAY\",\"startTime\":\"08:00:00\",\"endTime\":\"10:00:00\",\"allowedSsids\":[\"campus-wifi\"],\"campusIpRange\":\"10.0.0.0/8\",\"boundaryPolygon\":[{\"lat\":21.0,\"lng\":105.0},{\"lat\":21.1,\"lng\":105.0},{\"lat\":21.1,\"lng\":105.1}],\"totalEnrolled\":30}")
[[ "$SESSION_CODE" == "200" || "$SESSION_CODE" == "201" ]] || fail "Create attendance session got $SESSION_CODE: $(cat /tmp/edutech_body.json)"
SESSION_ID=$(python -c "import json; print(json.load(open('/tmp/edutech_body.json'))['data'])" 2>/dev/null \
  || grep -oE '[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}' /tmp/edutech_body.json | head -1)
pass "Create attendance session ($SESSION_ID)"

# 6. Student check-in
CHECKIN_CODE=$(http_code -X POST "$BASE_URL/api/v1/attendance/check-in" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Client-IP: 10.0.0.50" \
  -d "{\"sessionId\":\"$SESSION_ID\",\"ssid\":\"campus-wifi\",\"clientIp\":\"10.0.0.50\",\"lat\":21.05,\"lng\":105.05,\"accuracy\":5.0,\"deviceId\":\"smoke-device\"}")
[[ "$CHECKIN_CODE" == "200" || "$CHECKIN_CODE" == "201" ]] || fail "Check-in got $CHECKIN_CODE: $(cat /tmp/edutech_body.json)"
pass "Student check-in"

echo "=== All smoke checks completed ==="
