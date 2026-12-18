#!/usr/bin/env bash
# Dùng: summarize.sh "<tên bộ test>" <thư mục chứa TEST-*.xml>
# Cộng tests/failures/errors/skipped từ các file Surefire XML và ghi vào Summary của job.
name="$1"
dir="$2"
tests=0; failures=0; errors=0; skipped=0
for f in "$dir"/TEST-*.xml; do
  [ -f "$f" ] || continue
  head=$(grep -m1 -o '<testsuite [^>]*>' "$f")
  t=$(echo "$head" | grep -o ' tests="[0-9]*"' | grep -o '[0-9]*')
  fl=$(echo "$head" | grep -o ' failures="[0-9]*"' | grep -o '[0-9]*')
  er=$(echo "$head" | grep -o ' errors="[0-9]*"' | grep -o '[0-9]*')
  sk=$(echo "$head" | grep -o ' skipped="[0-9]*"' | grep -o '[0-9]*')
  tests=$((tests + ${t:-0})); failures=$((failures + ${fl:-0}))
  errors=$((errors + ${er:-0})); skipped=$((skipped + ${sk:-0}))
done
line="${name}: ${tests} lượt chạy, $((tests - failures - errors - skipped)) pass, ${failures} fail, ${errors} lỗi, ${skipped} bỏ qua"
echo "$line"
if [ -n "$GITHUB_STEP_SUMMARY" ]; then
  echo "- ${line}" >> "$GITHUB_STEP_SUMMARY"
fi
