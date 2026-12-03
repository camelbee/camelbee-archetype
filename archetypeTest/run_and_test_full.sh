#!/bin/bash

# Script to run generated scripts, create microservices, and test each one
# INCLUDING integration tests and black-box tests (for Scenario 8)
# Deleting successfully generated and tested microservices to save space

# Create necessary directories
mkdir -p generated_microservices/test_results
mkdir -p generated_microservices/results

# Initialize counters
total_scripts=0
generation_success=0
generation_failure=0
quality_success=0
quality_failure=0
compile_success=0
compile_failure=0
unit_test_success=0
unit_test_failure=0
integration_test_success=0
integration_test_failure=0
blackbox_test_success=0
blackbox_test_failure=0

# Clear or create the log files
> generated_microservices/test_results/success.log
> generated_microservices/test_results/failure.log
> generated_microservices/test_results/detailed_errors.log

echo "==================================================="
echo "Starting FULL microservice generation and testing"
echo "(includes integration + black-box tests)"
echo "==================================================="

# Build list of scripts to process
SCRIPT_LIST=$(find generated_scripts -maxdepth 1 -name '*.sh' -type f | sort)
if [ -z "$SCRIPT_LIST" ]; then
  echo "No scripts found in generated_scripts directory"
  exit 1
fi

# Process all scripts in the generated_scripts directory
for SCRIPT_PATH in $SCRIPT_LIST; do

  total_scripts=$((total_scripts + 1))
  script_name=$(basename "$SCRIPT_PATH")

  echo "==================================================="
  echo "Processing script #$total_scripts: $script_name"
  echo "==================================================="

  # Extract artifact ID from the script
  artifact_id=$(grep -o -E '\-DartifactId=[^ ]+' "$SCRIPT_PATH" | cut -d= -f2)
  if [ -z "$artifact_id" ]; then
    error_msg="Could not determine artifact ID from script"
    echo "ERROR: $error_msg"
    echo "$script_name: GENERATION FAILURE - $error_msg" >> "generated_microservices/test_results/failure.log"
    echo "===== ERROR in $script_name =====" >> "generated_microservices/test_results/detailed_errors.log"
    echo "$error_msg" >> "generated_microservices/test_results/detailed_errors.log"
    echo "" >> "generated_microservices/test_results/detailed_errors.log"
    generation_failure=$((generation_failure + 1))
    continue
  fi

  echo "Generating microservice with artifact ID: $artifact_id"

  # Create a temporary file to capture generation output
  gen_output_file=$(mktemp)

  # Execute the script to generate the microservice
  bash "$SCRIPT_PATH" > "$gen_output_file" 2>&1
  generation_status=$?

  if [ $generation_status -ne 0 ]; then
    error_msg="Failed to generate microservice - Exit code: $generation_status"
    echo "ERROR: $error_msg"
    echo "$artifact_id: GENERATION FAILURE - $error_msg" >> "generated_microservices/test_results/failure.log"
    echo "===== GENERATION ERROR for $artifact_id =====" >> "generated_microservices/test_results/detailed_errors.log"
    echo "Script: $script_name" >> "generated_microservices/test_results/detailed_errors.log"
    echo "Exit code: $generation_status" >> "generated_microservices/test_results/detailed_errors.log"
    echo "Last 20 lines of output:" >> "generated_microservices/test_results/detailed_errors.log"
    tail -n 20 "$gen_output_file" >> "generated_microservices/test_results/detailed_errors.log"
    echo "" >> "generated_microservices/test_results/detailed_errors.log"
    generation_failure=$((generation_failure + 1))
    rm "$gen_output_file"
    continue
  fi

  rm "$gen_output_file"
  echo "Microservice generated successfully"
  generation_success=$((generation_success + 1))

  # Path to the generated microservice
  project_dir="generated_microservices/$artifact_id"

  # Check if the project directory exists
  if [ ! -d "$project_dir" ]; then
    error_msg="Project directory '$project_dir' not found after generation"
    echo "ERROR: $error_msg"
    echo "$artifact_id: PROJECT_DIR NOT FOUND - $error_msg" >> "generated_microservices/test_results/failure.log"
    echo "===== PROJECT DIR ERROR for $artifact_id =====" >> "generated_microservices/test_results/detailed_errors.log"
    echo "$error_msg" >> "generated_microservices/test_results/detailed_errors.log"
    echo "" >> "generated_microservices/test_results/detailed_errors.log"
    continue
  fi

  # Flag to track if any test failed
  test_failed=false

  # Go to the project directory
  cd "$project_dir" || {
    error_msg="Failed to cd into $project_dir"
    echo "ERROR: $error_msg"
    echo "$artifact_id: CD FAILURE - $error_msg" >> "../test_results/failure.log"
    echo "===== CD ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "$error_msg" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    test_failed=true
    continue
  }

  # ==================== QUALITY CHECKS ====================
  echo "==================================================="
  echo "Quality checks for: $artifact_id"
  echo "==================================================="

  echo "Running mvn verify -Pquality -DskipTests..."
  quality_log="../test_results/${artifact_id}-quality.log"
  mvn verify -Pquality -DskipTests > "$quality_log" 2>&1
  quality_status=$?

  if [ $quality_status -ne 0 ]; then
    error_msg="Quality checks failed with exit code $quality_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: QUALITY CHECK FAILURE - Exit code: $quality_status" >> "../test_results/failure.log"
    echo "===== QUALITY CHECK ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $quality_status" >> "../test_results/detailed_errors.log"
    echo "Error report from log:" >> "../test_results/detailed_errors.log"
    grep -A 20 "FAILURES\|BUILD FAILURE\|Quality" "$quality_log" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of quality check log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$quality_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    quality_failure=$((quality_failure + 1))
    test_failed=true
    cd - > /dev/null || exit 1
    continue
  fi

  echo "Quality checks passed"
  quality_success=$((quality_success + 1))

  # ==================== COMPILATION ====================
  echo "==================================================="
  echo "Compiling: $artifact_id"
  echo "==================================================="

  echo "Running mvn clean compile..."
  compile_log="../test_results/${artifact_id}-compile.log"
  mvn clean compile > "$compile_log" 2>&1
  compile_status=$?

  if [ $compile_status -ne 0 ]; then
    error_msg="Compilation failed with exit code $compile_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: COMPILE FAILURE - Exit code: $compile_status" >> "../test_results/failure.log"
    echo "===== COMPILATION ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $compile_status" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of compilation log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$compile_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    compile_failure=$((compile_failure + 1))
    test_failed=true
    cd - > /dev/null || exit 1
    continue
  fi

  echo "Compilation passed"
  compile_success=$((compile_success + 1))

  # ==================== UNIT TESTS ====================
  echo "==================================================="
  echo "Unit tests for: $artifact_id"
  echo "==================================================="

  echo "Running mvn test..."
  unit_test_log="../test_results/${artifact_id}-unit-tests.log"
  mvn test > "$unit_test_log" 2>&1
  unit_test_status=$?

  if [ $unit_test_status -ne 0 ]; then
    error_msg="Unit tests failed with exit code $unit_test_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: UNIT TEST FAILURE - Exit code: $unit_test_status" >> "../test_results/failure.log"
    echo "===== UNIT TEST ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $unit_test_status" >> "../test_results/detailed_errors.log"
    echo "Error report from log:" >> "../test_results/detailed_errors.log"
    grep -A 20 "FAILURES\|BUILD FAILURE" "$unit_test_log" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of unit test log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$unit_test_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    unit_test_failure=$((unit_test_failure + 1))
    test_failed=true
    cd - > /dev/null || exit 1
    continue
  fi

  echo "Unit tests passed"
  unit_test_success=$((unit_test_success + 1))

  # ==================== INTEGRATION TESTS ====================
  echo "==================================================="
  echo "Integration tests for: $artifact_id"
  echo "==================================================="

  echo "Running mvn jacoco:prepare-agent failsafe:integration-test failsafe:verify..."
  integration_test_log="../test_results/${artifact_id}-integration-tests.log"
  mvn jacoco:prepare-agent failsafe:integration-test failsafe:verify > "$integration_test_log" 2>&1
  integration_test_status=$?

  if [ $integration_test_status -ne 0 ]; then
    error_msg="Integration tests failed with exit code $integration_test_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: INTEGRATION TEST FAILURE - Exit code: $integration_test_status" >> "../test_results/failure.log"
    echo "===== INTEGRATION TEST ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $integration_test_status" >> "../test_results/detailed_errors.log"
    echo "Error report from log:" >> "../test_results/detailed_errors.log"
    grep -A 20 "FAILURES\|BUILD FAILURE\|Tests run:.*Failures:" "$integration_test_log" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of integration test log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$integration_test_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    integration_test_failure=$((integration_test_failure + 1))
    test_failed=true
    # Don't continue - still try blackbox tests to collect all failures
  else
    echo "Integration tests passed"
    integration_test_success=$((integration_test_success + 1))
  fi

  # ==================== BLACK-BOX TESTS ====================
  echo "==================================================="
  echo "Black-box tests for: $artifact_id"
  echo "==================================================="

  echo "Running mvn verify -Pblack-box-test..."
  blackbox_test_log="../test_results/${artifact_id}-blackbox-tests.log"
  mvn verify -Pblack-box-test > "$blackbox_test_log" 2>&1
  blackbox_test_status=$?

  if [ $blackbox_test_status -ne 0 ]; then
    error_msg="Black-box tests failed with exit code $blackbox_test_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: BLACKBOX TEST FAILURE - Exit code: $blackbox_test_status" >> "../test_results/failure.log"
    echo "===== BLACKBOX TEST ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $blackbox_test_status" >> "../test_results/detailed_errors.log"
    echo "Error report from log:" >> "../test_results/detailed_errors.log"
    grep -A 20 "FAILURES\|BUILD FAILURE\|Tests run:.*Failures:" "$blackbox_test_log" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of blackbox test log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$blackbox_test_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    blackbox_test_failure=$((blackbox_test_failure + 1))
    test_failed=true
  else
    echo "Black-box tests passed"
    blackbox_test_success=$((blackbox_test_success + 1))
  fi

  echo "Pruning Docker (containers/networks/images/volumes) after black-box tests..."
  # The black-box compose builds a TAGGED image (camelbee/$artifact_id). `prune -f`
  # only reclaims DANGLING images, so that tag survives every prune and leaks ~700MB
  # per project until the Docker VM disk fills up. Remove it explicitly; `prune -af`
  # is not an option here because it would also evict the shared base images
  # (postgres, localstack, kafka, ...) and force a re-pull for every project.
  docker rmi -f "camelbee/${artifact_id}" >/dev/null 2>&1 || true
  docker system prune -f --volumes

  # Return to the original directory
  cd - > /dev/null || exit 1

  if [ "$test_failed" = false ]; then
    echo "SUCCESS: ALL tests passed for $artifact_id (quality + compile + unit + integration + blackbox)"
    echo "$artifact_id: SUCCESS (ALL LEVELS)" >> "generated_microservices/test_results/success.log"

    # Delete the successful microservice project and its log files to save space
    echo "Deleting successfully tested microservice: $artifact_id"
    rm -rf "$project_dir"
    rm -f "generated_microservices/test_results/${artifact_id}-quality.log"
    rm -f "generated_microservices/test_results/${artifact_id}-compile.log"
    rm -f "generated_microservices/test_results/${artifact_id}-unit-tests.log"
    rm -f "generated_microservices/test_results/${artifact_id}-integration-tests.log"
    rm -f "generated_microservices/test_results/${artifact_id}-blackbox-tests.log"
  fi

  echo "==================================================="
  echo "Completed processing: $script_name"
  echo "==================================================="
done

# Print summary
echo "==================================================="
echo "FULL TEST SUMMARY"
echo "==================================================="
echo "Total scripts processed:        $total_scripts"
echo ""
echo "Generation successful:          $generation_success"
echo "Generation failed:              $generation_failure"
echo ""
echo "Quality checks successful:      $quality_success"
echo "Quality checks failed:          $quality_failure"
echo ""
echo "Compilation successful:         $compile_success"
echo "Compilation failed:             $compile_failure"
echo ""
echo "Unit tests successful:          $unit_test_success"
echo "Unit tests failed:              $unit_test_failure"
echo ""
echo "Integration tests successful:   $integration_test_success"
echo "Integration tests failed:       $integration_test_failure"
echo ""
echo "Black-box tests successful:     $blackbox_test_success"
echo "Black-box tests failed:         $blackbox_test_failure"
echo ""
echo "Test logs: generated_microservices/test_results/"
echo "Error details: generated_microservices/test_results/detailed_errors.log"
echo "Successfully tested microservices have been deleted to save space"
echo "Only microservices with errors have been preserved for debugging"
echo "==================================================="

exit 0