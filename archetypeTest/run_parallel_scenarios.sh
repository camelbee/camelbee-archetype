#!/bin/bash

# =============================================================================
# Parallel Scenario Test Runner
# =============================================================================
# Splits generated scripts by scenario (s1-s9), runs each scenario's tests
# in parallel, then merges results.
#
# Usage:
#   ./run_parallel_scenarios.sh --generate    (generate + test in one go)
#   ./run_parallel_scenarios.sh               (test already generated scripts)
#
# Each scenario runs in its own directory with its own test runner.
# All 9 scenarios execute in parallel, cutting total test time by ~9x.
# =============================================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

# If --generate flag, run the generator first
if [[ "$1" == "--generate" ]]; then
  echo "==================================================="
  echo "Step 1: Generating scenario scripts"
  echo "==================================================="
  bash generate_scenarios.sh
  echo ""
fi

# Check that scenario folders exist (created by generate_scenarios.sh)
if [ ! -d "scenario1/generated_scripts" ]; then
  echo "ERROR: No scenario folders found."
  echo ""
  echo "Either:"
  echo "  1. Run with --generate flag: ./run_parallel_scenarios.sh --generate"
  echo "  2. Or run generate_scenarios.sh first"
  exit 1
fi

# Count scripts per scenario
echo "==================================================="
echo "Scenario overview"
echo "==================================================="

total_scripts=0
for s in 1 2 3 4 5 6 7 8 9; do
  count=$(find "scenario${s}/generated_scripts" -name '*.sh' 2>/dev/null | wc -l)
  echo "Scenario ${s}: ${count} scripts"
  total_scripts=$((total_scripts + count))
done

# Create merged results directory
rm -rf merged_results
mkdir -p merged_results

echo ""
echo "==================================================="
echo "Launching 9 scenarios in parallel ($total_scripts total scripts)"
echo "==================================================="
echo "Start time: $(date)"
echo ""

# Launch all 8 scenarios in parallel
pids=()
for s in 1 2 3 4 5 6 7 8 9; do
  scenario_dir="scenario${s}"
  log_file="merged_results/scenario${s}.log"

  # Only launch if scenario has scripts
  script_count=$(find "${scenario_dir}/generated_scripts" -name '*.sh' 2>/dev/null | wc -l)
  if [ "$script_count" -eq 0 ]; then
    echo "  Scenario ${s}: SKIPPED (no scripts)"
    continue
  fi

  echo "  Scenario ${s}: launching ${script_count} scripts..."
  (
    cd "${scenario_dir}"
    bash run_and_test.sh
  ) > "$log_file" 2>&1 &

  pids+=("$!:$s")
  echo "    PID: ${!}"
done

echo ""
echo "All scenarios launched. Waiting for completion..."
echo "Monitor progress: tail -f $(pwd)/merged_results/scenario*.log"
echo ""

# Wait for all scenarios and track exit codes
failed_scenarios=()
for entry in "${pids[@]}"; do
  pid="${entry%%:*}"
  s="${entry##*:}"
  if wait "$pid"; then
    echo "Scenario ${s} completed successfully (PID $pid)"
  else
    echo "Scenario ${s} COMPLETED WITH FAILURES (PID $pid)"
    failed_scenarios+=($s)
  fi
done

echo ""
echo "==================================================="
echo "Merging results"
echo "==================================================="

# Merge all success/failure logs
> merged_results/success.log
> merged_results/failure.log
> merged_results/detailed_errors.log

for s in 1 2 3 4 5 6 7 8 9; do
  scenario_dir="scenario${s}"
  results_dir="${scenario_dir}/generated_microservices/test_results"

  if [ -f "${results_dir}/success.log" ]; then
    cat "${results_dir}/success.log" >> merged_results/success.log
  fi
  if [ -f "${results_dir}/failure.log" ]; then
    cat "${results_dir}/failure.log" >> merged_results/failure.log
  fi
  if [ -f "${results_dir}/detailed_errors.log" ] && [ -s "${results_dir}/detailed_errors.log" ]; then
    echo "===== SCENARIO ${s} ERRORS =====" >> merged_results/detailed_errors.log
    cat "${results_dir}/detailed_errors.log" >> merged_results/detailed_errors.log
    echo "" >> merged_results/detailed_errors.log
  fi
done

# Count results
total_success=$(wc -l < merged_results/success.log | tr -d ' ')
total_failures=$(wc -l < merged_results/failure.log | tr -d ' ')

echo ""
echo "==================================================="
echo "PARALLEL TEST SUMMARY"
echo "==================================================="
echo "End time:  $(date)"
echo ""
echo "Total scripts:  $total_scripts"
echo "Passed:         $total_success"
echo "Failed:         $total_failures"
echo ""

if [ "$total_failures" -gt 0 ]; then
  echo "FAILED TESTS:"
  cat merged_results/failure.log
  echo ""
  echo "See merged_results/detailed_errors.log for details"
fi

echo ""
echo "Results: $(pwd)/merged_results/"
echo "  success.log         - all passed tests"
echo "  failure.log         - all failed tests"
echo "  detailed_errors.log - error details"
echo "  scenario[1-9].log   - per-scenario output"
echo "==================================================="

# Scenario folders preserved for individual re-runs
echo ""
echo "Scenario folders preserved. To re-run a single scenario:"
echo "  cd scenario{N} && bash run_and_test.sh"

# Exit with failure if any tests failed
if [ "$total_failures" -gt 0 ]; then
  exit 1
fi

exit 0
