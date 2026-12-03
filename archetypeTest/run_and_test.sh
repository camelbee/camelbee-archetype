#!/bin/bash

# Script to run all generated scripts, create microservices, and immediately test each one
# With enhanced error logging and quality checks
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
test_success=0
test_failure=0

# Clear or create the log files
> generated_microservices/test_results/success.log
> generated_microservices/test_results/failure.log
> generated_microservices/test_results/detailed_errors.log

echo "==================================================="
echo "Starting microservice generation and testing process"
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

  echo "==================================================="
  echo "Quality checks for microservice: $artifact_id"
  echo "==================================================="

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

  # Run quality checks
  echo "Running mvn verify -Pquality -DskipTests..."
  quality_log="../test_results/${artifact_id}-quality.log"
  mvn verify -Pquality -DskipTests > "$quality_log" 2>&1
  quality_status=$?

  # Check if quality checks were successful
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

  echo "Quality checks passed successfully"
  quality_success=$((quality_success + 1))

  echo "==================================================="
  echo "Testing microservice: $artifact_id"
  echo "==================================================="

  # Run Maven clean and compile
  echo "Running mvn clean compile..."
  compile_log="../test_results/${artifact_id}-compile.log"
  mvn clean compile > "$compile_log" 2>&1
  compile_status=$?

  # Check if compilation was successful
  if [ $compile_status -ne 0 ]; then
    error_msg="Compilation failed with exit code $compile_status"
    echo "FAILURE: $error_msg"
    echo "$artifact_id: COMPILE FAILURE - Exit code: $compile_status" >> "../test_results/failure.log"
    echo "===== COMPILATION ERROR for $artifact_id =====" >> "../test_results/detailed_errors.log"
    echo "Exit code: $compile_status" >> "../test_results/detailed_errors.log"
    echo "Last 50 lines of compilation log:" >> "../test_results/detailed_errors.log"
    tail -n 50 "$compile_log" >> "../test_results/detailed_errors.log"
    echo "" >> "../test_results/detailed_errors.log"
    test_failure=$((test_failure + 1))
    test_failed=true
    cd - > /dev/null || exit 1
    continue
  fi

  # Run unit tests
  echo "Running unit tests..."
  unit_test_log="../test_results/${artifact_id}-unit-tests.log"
  mvn test > "$unit_test_log" 2>&1
  unit_test_status=$?

  # Check if unit tests were successful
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
    test_failure=$((test_failure + 1))
    test_failed=true
    cd - > /dev/null || exit 1
    continue
  fi

  # Return to the original directory
  cd - > /dev/null || exit 1

  if [ "$test_failed" = false ]; then
    echo "SUCCESS: All quality checks and tests passed for $artifact_id"
    echo "$artifact_id: SUCCESS" >> "generated_microservices/test_results/success.log"
    test_success=$((test_success + 1))

    # Delete the successful microservice project and its log files to save space
    echo "Deleting successfully tested microservice: $artifact_id"
    rm -rf "$project_dir"
    rm -f "generated_microservices/test_results/${artifact_id}-quality.log"
    rm -f "generated_microservices/test_results/${artifact_id}-compile.log"
    rm -f "generated_microservices/test_results/${artifact_id}-unit-tests.log"
  fi

  echo "==================================================="
  echo "Completed processing script: $script_name"
  echo "==================================================="
done

# Print summary
echo "==================================================="
echo "Process Summary"
echo "==================================================="
echo "Total scripts processed: $total_scripts"
echo "Generation successful: $generation_success"
echo "Generation failed: $generation_failure"
echo "Quality checks successful: $quality_success"
echo "Quality checks failed: $quality_failure"
echo "Testing successful: $test_success"
echo "Testing failed: $test_failure"
echo "Test logs are available in generated_microservices/test_results/"
echo "Detailed error information is in generated_microservices/test_results/detailed_errors.log"
echo "Successfully generated, checked, and tested microservices have been deleted to save space"
echo "Only microservices with errors have been preserved for debugging"
echo "==================================================="

exit 0