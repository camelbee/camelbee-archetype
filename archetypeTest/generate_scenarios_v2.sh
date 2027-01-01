#!/bin/bash

# generate_scenarios_v2.sh — v2 of generate_scenarios.sh. Changes vs v1:
#   1. Scenario 8 backend detail variants now include the four LANGCHAIN4JAGENT
#      provider-MCP combos (OPENAI-MCP, ANTHROPIC-MCP, MISTRALAI-MCP,
#      OLLAMA-MCP), so the MCP tool-calling itests actually run.
#   2. Scenario 1 vendor rotations are decoupled (JPA offset +3 vs SQL,
#      LANGCHAIN4JEMBEDDING offset +2 vs LANGCHAIN4JAGENT) so mixed DB vendors
#      and more agent-provider x embedding-vendor pairs occur in one project.
#   3. NEW Scenario 10: sampled interface x backend 1x1 pairs beyond REST/MOCK,
#      run with run_and_test_full.sh (integration + blackbox) — every interface
#      and every backend gets at least one runtime-tested pairing.
#   4. NEW Scenario 11: multi-format detail SUBSETS (2-format pairs and
#      full-minus-one triples) to a MOCK backend, compile+unit level. v1 only
#      ever rendered single formats or the full format set (kitchen sink).
#   5. NEW Scenario 12: the six client-returning interfaces (REST, SOAP, MCP,
#      GRAPHQL, WEBSOCKET, GRPC) in ONE project -> JMS-only backend, FULL tests.
#      Covers the "backend returns no body" path (e.g. MCP tool null result).
# NOTE: run_parallel_scenarios.sh hardcodes scenarios 1-9; run scenarios 10, 11
# and 12 manually (cd scenario{10,11,12} && bash run_and_test.sh).

# Define the base Maven command
BASE_CMD="mvn archetype:generate -B -DarchetypeGroupId=io.camelbee -DarchetypeArtifactId=camelbee-archetype -DarchetypeVersion=5.0.0"

# Define common parameters
GROUP_ID="my.company"
VERSION="1.0-SNAPSHOT"
PACKAGE="io.camelbee.test.scenario"
FRAMEWORKS=("QUARKUS" "SPRINGBOOT")
# Portable lowercase conversion. Avoids `declare -A` associative arrays,
# which are silently broken on macOS's default bash 3.2 — both keys collapse
# to index 0 and the second assignment wins, so every QUARKUS artifact gets
# labeled "springboot". Use a function so this works on any bash version.
framework_lower() { echo "$1" | tr '[:upper:]' '[:lower:]'; }
SERVICE_NAME="camelbeeSoap"

# Define all possible interfaces and their details
INTERFACES=("REST" "SOAP" "FILE" "JMS" "KAFKA" "SQL" "JPA" "AMQP" "MCP" "GRAPHQL" "WEBSOCKET" "GRPC" "MQTT" "RABBITMQ" "AWSSQS" "CASSANDRA" "MONGODB" "AWSDYNAMODB" "AWSS3" "FTP" "SFTP")
INTERFACE_DETAILS=(
  "AVRO-JSON-PROTO-XML"  # REST
  "SOAP"                 # SOAP
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # FILE
  "AVRO-JSON-PROTO-XML"  # JMS
  "AVRO-JSON-PROTO-XML"  # KAFKA
  "MARIADB-AVRO-JSON-PROTO-XML"  # SQL
  "ORACLE-AVRO-JSON-PROTO-XML"   # JPA
  "AVRO-JSON-PROTO-XML"  # AMQP
  "MCP"                 # MCP
  "GRAPHQL"             # GRAPHQL
  "AVRO-JSON-PROTO-XML"  # WEBSOCKET
  "GRPC"                # GRPC
  "AVRO-JSON-PROTO-XML"  # MQTT
  "AVRO-JSON-PROTO-XML"  # RABBITMQ
  "JSON-XML"             # AWSSQS (text-based only: JSON, XML)
  "AVRO-JSON-PROTO-XML"  # CASSANDRA
  "AVRO-JSON-PROTO-XML"  # MONGODB
  "AVRO-JSON-PROTO-XML"  # AWSDYNAMODB
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # AWSS3 (same as FILE)
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # FTP (same as FILE)
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # SFTP (same as FILE)
)

# Define all operations
OPERATIONS=("LSO" "CRO" "CRB" "GEO" "REO" "UPO" "DEO")

# Define operation constraints
# GEO (getorder) and LSO (list order) are only available for REST, SOAP interfaces
# and for REST, SOAP, SQL, JPA backends
RESTRICTED_OPS=("LSO" "GEO")
RESTRICTED_INTERFACES=("REST" "SOAP" "MCP" "GRAPHQL" "WEBSOCKET" "GRPC")
RESTRICTED_BACKENDS=("REST" "SOAP" "SQL" "JPA" "GRPC" "MOCK" "CASSANDRA" "MONGODB" "AWSDYNAMODB" "LANGCHAIN4JEMBEDDING")

# Backends that only support CRO (stateless request->response invocation - LSO, GEO, REO,
# UPO, DEO are not meaningful). See CLAUDE.md's LANGCHAIN4JAGENT section.
CRO_ONLY_BACKENDS=("LANGCHAIN4JAGENT")

# Define operation dependencies
# When an interface has CRB, a backend must have CRO to handle the flow
OPERATION_DEPENDENCIES=(
  "CRB:CRO" # CRB depends on CRO
)

# Define all backends and their details
BACKENDS=("REST" "SOAP" "FILE" "JMS" "KAFKA" "SQL" "JPA" "AMQP" "GRPC" "MOCK" "MQTT" "RABBITMQ" "AWSSQS" "CASSANDRA" "MONGODB" "AWSDYNAMODB" "AWSS3" "AWSSNS" "CACHE" "FTP" "SFTP" "LANGCHAIN4JAGENT" "LANGCHAIN4JEMBEDDING")
BACKEND_DETAILS=(
  "PROTO"       # REST
  "SOAP"        # SOAP
  "AVRO"        # FILE
  "AVRO"        # JMS
  "AVRO"        # KAFKA
  "MSSQL"       # SQL
  "PROTO"       # JPA
  "AVRO"        # AMQP
  "GRPC"        # GRPC
  "MOCK"        # MOCK
  "JSON"        # MQTT
  "JSON"        # RABBITMQ
  "JSON"        # AWSSQS
  "JSON"        # CASSANDRA
  "JSON"        # MONGODB
  "JSON"        # AWSDYNAMODB
  "JSON"        # AWSS3
  "JSON"        # AWSSNS
  "INFINISPAN"  # CACHE
  "AVRO"        # FTP
  "AVRO"        # SFTP
  "OPENAI"      # LANGCHAIN4JAGENT
  "INMEMORY"    # LANGCHAIN4JEMBEDDING
)

# SQL/JPA database options
DB_OPTIONS=("MARIADB" "MYSQL" "MSSQL" "ORACLE" "POSTGRESQL" "DB2")

# CACHE backend vendor options (rotated through scenarios)
CACHE_OPTIONS=("REDIS" "VALKEY" "CAFFEINE" "INFINISPAN")

# LANGCHAIN4JAGENT backend provider options (rotated through scenarios)
LANGCHAIN4JAGENT_OPTIONS=("OPENAI" "ANTHROPIC" "MISTRALAI" "OLLAMA")

# LANGCHAIN4JEMBEDDING backend vendor options (rotated through scenarios).
# This is the complete vendor set — PINECONE was removed from the archetype entirely
# (2026-07-16, cloud-only client; see CLAUDE.md's LANGCHAIN4JEMBEDDING section).
LANGCHAIN4JEMBEDDING_OPTIONS=("QDRANT" "WEAVIATE" "PGVECTOR" "INMEMORY")

# Content type combinations for standard interfaces
CONTENT_TYPES=("AVRO" "JSON" "PROTO" "XML")

# Content type combinations for FILE interface - includes standard types plus CSV formats
FILE_CONTENT_TYPES=("AVRO" "JSON" "PROTO" "XML" "CSVJ" "CSVX" "CSVP" "CSVA")

# Content type combinations for text-only interfaces/backends (AWSSQS, AWSSNS)
TEXT_ONLY_CONTENT_TYPES=("JSON" "XML")

# Helper function to join array elements with a separator
join_by() {
  local IFS="$1"
  shift
  echo "$*"
}

# Kafka Schema Registry augmentation helpers.
# Policy: whenever Kafka appears with an AVRO format, also emit a parallel
# variant with `-SCHEMAREGISTRY` appended to Kafka's detail token. SR is
# Avro-only (Apicurio-backed) — see archetype-post-generate.groovy line ~1113
# and feedback_no_sr_substring_in_details memory. The augmentation is
# position-aware so SCHEMAREGISTRY only ever lands inside Kafka's detail
# entry, never any other interface/backend.
KAFKA_SR_TOKEN="SCHEMAREGISTRY"

# has_kafka_avro <names_csv> <details_csv>
# Returns 0 (true) iff the (names,details) pair has a KAFKA entry whose
# detail contains AVRO and does not already contain SCHEMAREGISTRY.
has_kafka_avro() {
  local names_csv="$1"
  local details_csv="$2"
  local IFS=','
  local -a names=($names_csv)
  local -a details=($details_csv)
  local i
  for ((i=0; i<${#names[@]}; i++)); do
    if [[ "${names[$i]}" == "KAFKA" \
       && "${details[$i]}" == *"AVRO"* \
       && "${details[$i]}" != *"${KAFKA_SR_TOKEN}"* ]]; then
      return 0
    fi
  done
  return 1
}

# augment_kafka_sr <names_csv> <details_csv>
# Echoes a new details_csv with `-SCHEMAREGISTRY` appended to every Kafka
# entry whose detail contains AVRO. Non-Kafka entries are left untouched.
augment_kafka_sr() {
  local names_csv="$1"
  local details_csv="$2"
  local IFS=','
  local -a names=($names_csv)
  local -a details=($details_csv)
  local i
  for ((i=0; i<${#names[@]}; i++)); do
    if [[ "${names[$i]}" == "KAFKA" \
       && "${details[$i]}" == *"AVRO"* \
       && "${details[$i]}" != *"${KAFKA_SR_TOKEN}"* ]]; then
      details[$i]="${details[$i]}-${KAFKA_SR_TOKEN}"
    fi
  done
  ( IFS=','; echo "${details[*]}" )
}

# write_scripts <scenario_dir> <basename> <artifact_id> <framework> \
#               <interfaces_csv> <interfacesDetails_csv> <interfacesOps_csv> \
#               <backends_csv> <backendsDetails_csv> <backendsOps_csv>
# Writes the compact + formatted scripts to scenario_dir/{generated,formatted}_scripts/<basename>.sh.
write_scripts() {
  local scenario_dir="$1"; local basename="$2"; local aid="$3"; local fw="$4"
  local ifs_="$5"; local ifd="$6"; local ifo="$7"
  local bks="$8"; local bkd="$9"; local bko="${10}"
  local cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$aid -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$fw -DserviceName=$SERVICE_NAME -Dinterfaces=$ifs_ -DinterfacesDetails=$ifd -DinterfacesOperations=$ifo -Dbackends=$bks -DbackendsDetails=$bkd -DbackendsOperations=$bko > results/${aid}.log 2>&1"
  echo "$cmd" > "${scenario_dir}/generated_scripts/${basename}.sh"
  chmod +x "${scenario_dir}/generated_scripts/${basename}.sh"
  local fcmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$aid \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$fw \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$ifs_ \\
  -DinterfacesDetails=$ifd \\
  -DinterfacesOperations=$ifo \\
  -Dbackends=$bks \\
  -DbackendsDetails=$bkd \\
  -DbackendsOperations=$bko > results/${aid}.log 2>&1"
  echo "$fcmd" > "${scenario_dir}/formatted_scripts/${basename}.sh"
  chmod +x "${scenario_dir}/formatted_scripts/${basename}.sh"
}

# maybe_emit_sr <scenario_dir> <basename> <artifact_id> <framework> \
#               <interfaces_csv> <interfacesDetails_csv> <interfacesOps_csv> \
#               <backends_csv> <backendsDetails_csv> <backendsOps_csv>
# If the (interfaces,details)/(backends,details) pair has Kafka+AVRO, emit a
# parallel SR-augmented script with `-sr` appended to basename + artifact id.
# Returns 0 when an SR variant was emitted (so callers can bump counters).
maybe_emit_sr() {
  local scenario_dir="$1"; local basename="$2"; local aid="$3"; local fw="$4"
  local ifs_="$5"; local ifd="$6"; local ifo="$7"
  local bks="$8"; local bkd="$9"; local bko="${10}"
  if has_kafka_avro "$ifs_" "$ifd" || has_kafka_avro "$bks" "$bkd"; then
    local sr_ifd sr_bkd
    sr_ifd=$(augment_kafka_sr "$ifs_" "$ifd")
    sr_bkd=$(augment_kafka_sr "$bks" "$bkd")
    write_scripts "$scenario_dir" "${basename}-sr" "${aid}-sr" "$fw" \
                  "$ifs_" "$sr_ifd" "$ifo" "$bks" "$sr_bkd" "$bko"
    return 0
  fi
  return 1
}

# Helper function to get all operations as a comma-separated string
get_all_operations() {
  join_by "-" "${OPERATIONS[@]}"
}

# Helper function to get a specific operation
get_one_operation() {
  echo "${OPERATIONS[$1]}"
}

# Helper function to check if an operation is allowed for an interface
is_operation_allowed_for_interface() {
  local operation="$1"
  local interface="$2"

  # Check if operation is restricted
  local is_restricted=false
  for restricted_op in "${RESTRICTED_OPS[@]}"; do
    if [[ "$operation" == "$restricted_op" ]]; then
      is_restricted=true
      break
    fi
  done

  # If not restricted, allowed for all interfaces
  if [[ "$is_restricted" == "false" ]]; then
    return 0
  fi

  # If restricted, check if interface is in allowed list
  for allowed_interface in "${RESTRICTED_INTERFACES[@]}"; do
    if [[ "$interface" == "$allowed_interface" ]]; then
      return 0
    fi
  done

  return 1
}

# Helper function to check if an operation is allowed for a backend
is_operation_allowed_for_backend() {
  local operation="$1"
  local backend="$2"

  # Check if operation is CRB (excluded from backends)
  if [[ "$operation" == "CRB" ]]; then
    return 1
  fi

  # CRO-only backends (e.g. LANGCHAIN4JAGENT): only CRO is meaningful
  for cro_only_backend in "${CRO_ONLY_BACKENDS[@]}"; do
    if [[ "$backend" == "$cro_only_backend" ]]; then
      if [[ "$operation" == "CRO" ]]; then
        return 0
      else
        return 1
      fi
    fi
  done

  # Check if operation is restricted
  local is_restricted=false
  for restricted_op in "${RESTRICTED_OPS[@]}"; do
    if [[ "$operation" == "$restricted_op" ]]; then
      is_restricted=true
      break
    fi
  done

  # If not restricted, allowed for all backends
  if [[ "$is_restricted" == "false" ]]; then
    return 0
  fi

  # If restricted, check if backend is in allowed list
  for allowed_backend in "${RESTRICTED_BACKENDS[@]}"; do
    if [[ "$backend" == "$allowed_backend" ]]; then
      return 0
    fi
  done

  return 1
}

# Helper function to check if a content type is a CSV format
is_csv_format() {
  local content_type="$1"
  if [[ "$content_type" == "CSVJ" || "$content_type" == "CSVX" || "$content_type" == "CSVP" || "$content_type" == "CSVA" ]]; then
    return 0
  fi
  return 1
}

# Helper function to get backend detail for text-only backends (AWSSQS, AWSSNS)
# Maps non-text content types to JSON
get_text_only_backend_detail() {
  local content_type="$1"
  if [[ "$content_type" == "JSON" || "$content_type" == "XML" ]]; then
    echo "$content_type"
  else
    echo "JSON"
  fi
}

# Helper function to check if interface/backend is text-only (JSON, XML only)
is_text_only() {
  local name="$1"
  if [[ "$name" == "AWSSQS" || "$name" == "AWSSNS" ]]; then
    return 0
  fi
  return 1
}

# Helper function to map CSV formats to standard formats for backends
map_csv_to_standard() {
  local content_type="$1"
  case "$content_type" in
    "CSVJ") echo "JSON" ;;
    "CSVX") echo "XML" ;;
    "CSVP") echo "PROTO" ;;
    "CSVA") echo "AVRO" ;;
    *) echo "$content_type" ;;
  esac
}

# Counter for generated combinations
counter=0
total_count=0

# Function to calculate expected combinations
calculate_total_combinations() {
  # For FILE/AWSS3/FTP/SFTP interfaces (4) with CSV formats (8 content types)
  file_combinations=$((2 * 4 * ${#FILE_CONTENT_TYPES[@]}))

  # For non-FILE-like interfaces (17: REST, SOAP, JMS, KAFKA, SQL, JPA, AMQP, MCP, GRAPHQL, WEBSOCKET, GRPC, MQTT, RABBITMQ, AWSSQS, CASSANDRA, MONGODB, AWSDYNAMODB) with standard content types (4)
  non_file_combinations=$((2 * 17 * ${#CONTENT_TYPES[@]}))

  # Scenario 1: One interface with all operations and all details, all backends all operations one detail
  total_count=$((file_combinations + non_file_combinations))

  # For FILE/AWSS3/FTP/SFTP interfaces with operations
  file_op_combinations=$((2 * 4 * ${#OPERATIONS[@]} * ${#FILE_CONTENT_TYPES[@]}))

  # For non-FILE-like interfaces with operations (17 interfaces)
  non_file_op_combinations=$((2 * 17 * ${#OPERATIONS[@]} * ${#CONTENT_TYPES[@]}))

  # Scenario 2: One interface with one operation and all details, all backends one operation one detail
  total_count=$((total_count + file_op_combinations + non_file_op_combinations))

  # Scenario 3: All interfaces all operations, one backend all operations one detail
  # With framework options: 2 * 23 backends * 4 content types (standard content types)
  total_count=$((total_count + 2 * ${#BACKENDS[@]} * ${#CONTENT_TYPES[@]}))

  # Scenario 4: All interfaces one operation, one backend one operation one detail
  # With framework options: 2 * 7 operations * 23 backends * 4 content types
  total_count=$((total_count + 2 * ${#OPERATIONS[@]} * ${#BACKENDS[@]} * ${#CONTENT_TYPES[@]}))

  # Scenario 5: One interface, one backend, all operations, all available content types
  # With framework options: 2 * 21 interfaces * 23 backends * 8 content types (max)
  total_count=$((total_count + 2 * ${#INTERFACES[@]} * ${#BACKENDS[@]} * ${#FILE_CONTENT_TYPES[@]}))

  # Scenario 6: One interface, one operation, one backend, one operation, one content type
  # With framework options: 2 * 21 interfaces * 7 operations * 23 backends * 1 content type
  total_count=$((total_count + 2 * ${#INTERFACES[@]} * ${#OPERATIONS[@]} * ${#BACKENDS[@]}))

  # Kafka+AVRO scripts are doubled with parallel `-sr` variants (SCHEMAREGISTRY).
  # Scenarios 10 and 11 (v2 additions) are small and also not counted here.
  # See the per-scenario "$script_count scripts" summary printed at the end of
  # this script for the actual total.

  echo "Expected to generate approximately $total_count combinations (excluding Kafka SR variants)"
}

# Create self-contained scenario folders
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
for s in 1 2 3 4 5 6 7 8 9 10 11 12; do
  mkdir -p "scenario${s}/generated_scripts"
  mkdir -p "scenario${s}/formatted_scripts"
  mkdir -p "scenario${s}/generated_microservices/test_results"
  mkdir -p "scenario${s}/generated_microservices/results"
  # Scenarios 8, 9, 10 and 12 use the full test runner (includes integration + blackbox tests)
  if [ "$s" -eq 8 ] || [ "$s" -eq 9 ] || [ "$s" -eq 10 ] || [ "$s" -eq 12 ]; then
    if [ -f "${SCRIPT_DIR}/run_and_test_full.sh" ]; then
      cp "${SCRIPT_DIR}/run_and_test_full.sh" "scenario${s}/run_and_test.sh"
      chmod +x "scenario${s}/run_and_test.sh"
    fi
  else
    # Copy standard test runner into each scenario folder
    if [ -f "${SCRIPT_DIR}/run_and_test.sh" ]; then
      cp "${SCRIPT_DIR}/run_and_test.sh" "scenario${s}/run_and_test.sh"
      chmod +x "scenario${s}/run_and_test.sh"
    fi
  fi
done

# Calculate and display expected combinations
calculate_total_combinations

# SCENARIO 1: One interface with all operations and all details, all backends all operations one detail
scenario_counter=0
echo "Generating Scenario 1: One interface with all operations and all details, all backends all operations one detail"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    # For each interface, get the operations it supports
    valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "${INTERFACES[$i]}"; then
        valid_ops+=("$op")
      fi
    done

    # Skip if no operations are allowed
    if [[ ${#valid_ops[@]} -eq 0 ]]; then
      continue
    fi

    # Select appropriate content types based on interface
    if [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
      # For FILE/AWSS3 interfaces, use FILE_CONTENT_TYPES (includes CSV formats)
      current_content_types=("${FILE_CONTENT_TYPES[@]}")
    elif is_text_only "${INTERFACES[$i]}"; then
      # For text-only interfaces (AWSSQS), use TEXT_ONLY_CONTENT_TYPES
      current_content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
    else
      # For other interfaces, use standard CONTENT_TYPES
      current_content_types=("${CONTENT_TYPES[@]}")
    fi

    for content_type in "${current_content_types[@]}"; do
      # Create artifact ID
      artifact_id="camelbee-s1-$(framework_lower "$framework")-${INTERFACES[$i]}-$content_type-$(( counter + 1 ))"

      # Prepare interface details based on content type
      if [[ ${INTERFACES[$i]} == "SQL" || ${INTERFACES[$i]} == "JPA" ]]; then
        # For SQL/JPA, prepend database option
        interface_detail="${DB_OPTIONS[0]}-$content_type"
      elif [[ ${INTERFACES[$i]} == "SOAP" ]]; then
        # For SOAP, use SOAP
        interface_detail="SOAP"
      elif [[ ${INTERFACES[$i]} == "MCP" ]]; then
        # For MCP, use MCP
        interface_detail="MCP"
      elif [[ ${INTERFACES[$i]} == "GRAPHQL" ]]; then
        # For GRAPHQL, use GRAPHQL
        interface_detail="GRAPHQL"
      elif [[ ${INTERFACES[$i]} == "GRPC" ]]; then
        # For GRPC, use GRPC
        interface_detail="GRPC"
      elif [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
        # For FILE/AWSS3, just use the content type directly (no appending CSV formats)
        interface_detail="$content_type"
      else
        # For others (including MQTT, RABBITMQ, AWSSQS, CASSANDRA, MONGODB, AWSDYNAMODB), use content type
        interface_detail="$content_type"
      fi

      # Get operations that can be supported
      all_ops=$(join_by "-" "${valid_ops[@]}")

      # Now select backends that can support at least one of the required operations
      backend_array=()
      backend_details_array=()
      backend_ops_array=()

      for backend in "${BACKENDS[@]}"; do
        # Check if this backend supports any of the needed operations
        backend_supports_needed_op=false
        backend_ops=()

        for op in "${valid_ops[@]}"; do
          if [[ "$op" != "CRB" ]] && is_operation_allowed_for_backend "$op" "$backend"; then
            backend_supports_needed_op=true
            backend_ops+=("$op")
          fi
        done

        # Skip this backend if it doesn't support any needed operations
        if [[ "$backend_supports_needed_op" == "false" ]]; then
          continue
        fi

        backend_array+=("$backend")

        if [[ $backend == "SOAP" ]]; then
          backend_details_array+=("SOAP")
        elif [[ $backend == "GRPC" ]]; then
          backend_details_array+=("GRPC")
        elif [[ $backend == "MOCK" ]]; then
          backend_details_array+=("MOCK")
        elif is_text_only "$backend"; then
          # AWSSQS and AWSSNS only support JSON and XML
          backend_details_array+=("$(get_text_only_backend_detail "$content_type")")
        elif [[ $backend == "SQL" ]]; then
          # Rotate through DB_OPTIONS for the SQL backend
          db_index=$((i % ${#DB_OPTIONS[@]}))
          backend_details_array+=("${DB_OPTIONS[$db_index]}")
        elif [[ $backend == "JPA" ]]; then
          # Offset JPA's rotation so SQL and JPA get DIFFERENT vendors in the
          # same project (two DB containers side by side)
          db_index=$(((i + 3) % ${#DB_OPTIONS[@]}))
          backend_details_array+=("${DB_OPTIONS[$db_index]}")
        elif [[ $backend == "CACHE" ]]; then
          # Rotate through CACHE_OPTIONS for CACHE backend
          cache_index=$((i % ${#CACHE_OPTIONS[@]}))
          backend_details_array+=("${CACHE_OPTIONS[$cache_index]}")
        elif [[ $backend == "LANGCHAIN4JAGENT" ]]; then
          agent_index=$((i % ${#LANGCHAIN4JAGENT_OPTIONS[@]}))
          backend_details_array+=("${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}")
        elif [[ $backend == "LANGCHAIN4JEMBEDDING" ]]; then
          # Offset vs LANGCHAIN4JAGENT's rotation so more provider x vendor pairs occur
          embedding_index=$(((i + 2) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]}))
          backend_details_array+=("${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}")
        else
          # Map CSV formats to standard formats for backends
          backend_content_type=$(map_csv_to_standard "$content_type")
          backend_details_array+=("$backend_content_type")
        fi

        # Backend operations - only include operations this backend supports
        backend_ops_str=$(join_by "-" "${backend_ops[@]}")

        # Ensure dependencies are met (if interface has CRB, backend should have CRO)
        if [[ "$all_ops" == *"CRB"* ]] && [[ "$backend_ops_str" != *"CRO"* ]] && is_operation_allowed_for_backend "CRO" "$backend"; then
          if [[ -z "$backend_ops_str" ]]; then
            backend_ops_str="CRO"
          else
            backend_ops_str="$backend_ops_str-CRO"
          fi
        fi

        backend_ops_array+=("$backend_ops_str")
      done

      # Skip if no backends can support any of the operations
      if [[ ${#backend_array[@]} -eq 0 ]]; then
        continue
      fi

      backends=$(join_by "," "${backend_array[@]}")
      backend_details=$(join_by "," "${backend_details_array[@]}")
      backend_ops_str=$(join_by "," "${backend_ops_array[@]}")

      # Create the command - compact format
      cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=${INTERFACES[$i]} -DinterfacesDetails=$interface_detail -DinterfacesOperations=$all_ops -Dbackends=$backends -DbackendsDetails=$backend_details -DbackendsOperations=$backend_ops_str > results/${artifact_id}.log 2>&1"

      # Write to file
      echo "$cmd" > "scenario1/generated_scripts/scenario1_${INTERFACES[$i]}_${content_type}_${counter}.sh"
      chmod +x "scenario1/generated_scripts/scenario1_${INTERFACES[$i]}_${content_type}_${counter}.sh"

      # Create formatted command with line breaks
      formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=${INTERFACES[$i]} \\
  -DinterfacesDetails=$interface_detail \\
  -DinterfacesOperations=$all_ops \\
  -Dbackends=$backends \\
  -DbackendsDetails=$backend_details \\
  -DbackendsOperations=$backend_ops_str > results/${artifact_id}.log 2>&1"

      # Write formatted command to file
      echo "$formatted_cmd" > "scenario1/formatted_scripts/scenario1_${INTERFACES[$i]}_${content_type}_${counter}.sh"
      chmod +x "scenario1/formatted_scripts/scenario1_${INTERFACES[$i]}_${content_type}_${counter}.sh"

      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))

      # Kafka+AVRO → parallel SR variant
      if maybe_emit_sr "scenario1" "scenario1_${INTERFACES[$i]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                       "${INTERFACES[$i]}" "$interface_detail" "$all_ops" \
                       "$backends" "$backend_details" "$backend_ops_str"; then
        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      fi
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 1"

# SCENARIO 2: One interface with one operation and all details, all backends one operation one detail
scenario_counter=0
echo "Generating Scenario 2: One interface with one operation and all details, all backends one operation one detail"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    for ((j=0; j<${#OPERATIONS[@]}; j++)); do
      # Skip if operation is not allowed for this interface
      if ! is_operation_allowed_for_interface "${OPERATIONS[$j]}" "${INTERFACES[$i]}"; then
        continue
      fi

      # Select appropriate content types based on interface
      if [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
        # For FILE/AWSS3 interfaces, use FILE_CONTENT_TYPES
        current_content_types=("${FILE_CONTENT_TYPES[@]}")
      elif is_text_only "${INTERFACES[$i]}"; then
        # For text-only interfaces (AWSSQS), use TEXT_ONLY_CONTENT_TYPES
        current_content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
      else
        # For other interfaces, use standard CONTENT_TYPES
        current_content_types=("${CONTENT_TYPES[@]}")
      fi

      for content_type in "${current_content_types[@]}"; do
        # Create artifact ID
        artifact_id="camelbee-s2-$(framework_lower "$framework")-${INTERFACES[$i]}-${OPERATIONS[$j]}-$content_type-$(( counter + 1 ))"

        # Prepare interface details based on content type
        if [[ ${INTERFACES[$i]} == "SQL" || ${INTERFACES[$i]} == "JPA" ]]; then
          interface_detail="${DB_OPTIONS[0]}-$content_type"
        elif [[ ${INTERFACES[$i]} == "SOAP" ]]; then
          interface_detail="SOAP"
        elif [[ ${INTERFACES[$i]} == "MCP" ]]; then
          # For MCP, use MCP
          interface_detail="MCP"
        elif [[ ${INTERFACES[$i]} == "GRAPHQL" ]]; then
          # For GRAPHQL, use GRAPHQL
          interface_detail="GRAPHQL"
        elif [[ ${INTERFACES[$i]} == "GRPC" ]]; then
          # For GRPC, use GRPC
          interface_detail="GRPC"
        elif [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
          # For FILE/AWSS3, just use the content type directly (no appending CSV formats)
          interface_detail="$content_type"
        else
          interface_detail="$content_type"
        fi

        # Prepare backends with one operation
        # Only include backends that support this operation
        backend_array=()
        backend_details_array=()
        backend_ops_array=()

        for ((b=0; b<${#BACKENDS[@]}; b++)); do
          backend="${BACKENDS[$b]}"

          # Skip if operation is not allowed for this backend
          if ! is_operation_allowed_for_backend "${OPERATIONS[$j]}" "$backend"; then
            # Special case: if interface operation is CRB, we need backends with CRO
            if [[ "${OPERATIONS[$j]}" == "CRB" ]] && is_operation_allowed_for_backend "CRO" "$backend"; then
              backend_array+=("$backend")

              if [[ $backend == "SOAP" ]]; then
                backend_details_array+=("SOAP")
              elif [[ $backend == "GRPC" ]]; then
                backend_details_array+=("GRPC")
              elif [[ $backend == "MOCK" ]]; then
                backend_details_array+=("MOCK")
              elif is_text_only "$backend"; then
                backend_details_array+=("$(get_text_only_backend_detail "$content_type")")
              elif [[ $backend == "SQL" || $backend == "JPA" ]]; then
                db_index=$(( (i+j+b) % ${#DB_OPTIONS[@]} ))
                backend_details_array+=("${DB_OPTIONS[$db_index]}")
              elif [[ $backend == "CACHE" ]]; then
                cache_index=$(( (i+j+b) % ${#CACHE_OPTIONS[@]} ))
                backend_details_array+=("${CACHE_OPTIONS[$cache_index]}")
              elif [[ $backend == "LANGCHAIN4JAGENT" ]]; then
                agent_index=$(( (i+j+b) % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
                backend_details_array+=("${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}")
              elif [[ $backend == "LANGCHAIN4JEMBEDDING" ]]; then
                embedding_index=$(( (i+j+b) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
                backend_details_array+=("${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}")
              else
                # Map CSV formats to standard formats for backends
                backend_content_type=$(map_csv_to_standard "$content_type")
                backend_details_array+=("$backend_content_type")
              fi

              backend_ops_array+=("CRO")
            fi
            continue
          fi

          backend_array+=("$backend")

          if [[ $backend == "SOAP" ]]; then
            backend_details_array+=("SOAP")
          elif [[ $backend == "GRPC" ]]; then
            backend_details_array+=("GRPC")
          elif [[ $backend == "MOCK" ]]; then
            backend_details_array+=("MOCK")
          elif is_text_only "$backend"; then
            # AWSSQS and AWSSNS only support JSON and XML
            backend_details_array+=("$(get_text_only_backend_detail "$content_type")")
          elif [[ $backend == "SQL" || $backend == "JPA" ]]; then
            # Use different DB options for each backend
            db_index=$(( (i+j+b) % ${#DB_OPTIONS[@]} ))
            backend_details_array+=("${DB_OPTIONS[$db_index]}")
          elif [[ $backend == "CACHE" ]]; then
            cache_index=$(( (i+j+b) % ${#CACHE_OPTIONS[@]} ))
            backend_details_array+=("${CACHE_OPTIONS[$cache_index]}")
          elif [[ $backend == "LANGCHAIN4JAGENT" ]]; then
            agent_index=$(( (i+j+b) % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
            backend_details_array+=("${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}")
          elif [[ $backend == "LANGCHAIN4JEMBEDDING" ]]; then
            embedding_index=$(( (i+j+b) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
            backend_details_array+=("${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}")
          else
            # Map CSV formats to standard formats for backends
            backend_content_type=$(map_csv_to_standard "$content_type")
            backend_details_array+=("$backend_content_type")
          fi

          # Each backend gets the same operation to ensure the interface operation is covered
          backend_ops_array+=("${OPERATIONS[$j]}")
        done

        # Skip if no backends support this operation
        if [[ ${#backend_array[@]} -eq 0 ]]; then
          continue
        fi

        backends=$(join_by "," "${backend_array[@]}")
        backend_details=$(join_by "," "${backend_details_array[@]}")
        backend_ops=$(join_by "," "${backend_ops_array[@]}")

        # Create the command - compact format
        cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=${INTERFACES[$i]} -DinterfacesDetails=$interface_detail -DinterfacesOperations=${OPERATIONS[$j]} -Dbackends=$backends -DbackendsDetails=$backend_details -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

        # Write to file
        echo "$cmd" > "scenario2/generated_scripts/scenario2_${INTERFACES[$i]}_${OPERATIONS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario2/generated_scripts/scenario2_${INTERFACES[$i]}_${OPERATIONS[$j]}_${content_type}_${counter}.sh"

        # Create formatted command with line breaks
        formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=${INTERFACES[$i]} \\
  -DinterfacesDetails=$interface_detail \\
  -DinterfacesOperations=${OPERATIONS[$j]} \\
  -Dbackends=$backends \\
  -DbackendsDetails=$backend_details \\
  -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

        # Write formatted command to file
        echo "$formatted_cmd" > "scenario2/formatted_scripts/scenario2_${INTERFACES[$i]}_${OPERATIONS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario2/formatted_scripts/scenario2_${INTERFACES[$i]}_${OPERATIONS[$j]}_${content_type}_${counter}.sh"

        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))

        # Kafka+AVRO → parallel SR variant
        if maybe_emit_sr "scenario2" "scenario2_${INTERFACES[$i]}_${OPERATIONS[$j]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                         "${INTERFACES[$i]}" "$interface_detail" "${OPERATIONS[$j]}" \
                         "$backends" "$backend_details" "$backend_ops"; then
          counter=$((counter + 1))
          scenario_counter=$((scenario_counter + 1))
        fi
      done
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 2"

# SCENARIO 3: All interfaces all operations, one backend all operations one detail
scenario_counter=0
echo "Generating Scenario 3: All interfaces all operations, one backend all operations one detail"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#BACKENDS[@]}; i++)); do
    # Determine which operations this backend supports
    valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_backend "$op" "${BACKENDS[$i]}"; then
        valid_ops+=("$op")
      fi
    done

    # Skip if no operations are allowed for this backend
    if [[ ${#valid_ops[@]} -eq 0 ]]; then
      continue
    fi

    # Select content types based on backend
    if is_text_only "${BACKENDS[$i]}"; then
      current_backend_content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
    else
      current_backend_content_types=("${CONTENT_TYPES[@]}")
    fi

    for content_type in "${current_backend_content_types[@]}"; do
      # Create artifact ID
      artifact_id="camelbee-s3-$(framework_lower "$framework")-${BACKENDS[$i]}-$content_type-$(( counter + 1 ))"

      # Determine which interfaces support at least one of the operations that this backend supports
      valid_interfaces=()
      interface_details_array=()
      interface_ops_array=()

      for interface in "${INTERFACES[@]}"; do
        # Check if this interface supports any of the operations that the backend supports
        interface_valid_ops=()
        for op in "${valid_ops[@]}"; do
          if is_operation_allowed_for_interface "$op" "$interface"; then
            interface_valid_ops+=("$op")
          fi
        done

        # Skip if no operations are shared between interface and backend
        if [[ ${#interface_valid_ops[@]} -eq 0 ]]; then
          continue
        fi

        valid_interfaces+=("$interface")

        # Set interface details
        if [[ $interface == "SQL" || $interface == "JPA" ]]; then
          interface_details_array+=("${DB_OPTIONS[0]}-$content_type")
        elif [[ $interface == "SOAP" ]]; then
          interface_details_array+=("SOAP")
        elif [[ $interface == "MCP" ]]; then
          interface_details_array+=("MCP")
        elif [[ $interface == "GRAPHQL" ]]; then
          interface_details_array+=("GRAPHQL")
        elif [[ $interface == "GRPC" ]]; then
          interface_details_array+=("GRPC")
        elif [[ $interface == "FILE" || $interface == "AWSS3" || $interface == "FTP" || $interface == "SFTP" ]]; then
          # For FILE/AWSS3, just use the content type directly
          interface_details_array+=("$content_type")
        else
          # Standard content type for REST, JMS, KAFKA, AMQP, WEBSOCKET, MQTT, RABBITMQ, AWSSQS, CASSANDRA, MONGODB, AWSDYNAMODB
          interface_details_array+=("$content_type")
        fi

        # Set interface operations - only include operations supported by both interface and backend
        interface_ops_array+=("$(join_by "-" "${interface_valid_ops[@]}")")
      done

      # Skip if no interfaces can work with this backend
      if [[ ${#valid_interfaces[@]} -eq 0 ]]; then
        continue
      fi

      interface_details=$(join_by "," "${interface_details_array[@]}")
      all_interfaces=$(join_by "," "${valid_interfaces[@]}")
      interface_ops_str=$(join_by "," "${interface_ops_array[@]}")

      # Prepare backend detail
      if [[ ${BACKENDS[$i]} == "SOAP" ]]; then
        backend_detail="SOAP"
      elif [[ ${BACKENDS[$i]} == "GRPC" ]]; then
        backend_detail="GRPC"
      elif [[ ${BACKENDS[$i]} == "MOCK" ]]; then
        backend_detail="MOCK"
      elif is_text_only "${BACKENDS[$i]}"; then
        # AWSSQS and AWSSNS only support JSON and XML
        backend_detail="$(get_text_only_backend_detail "$content_type")"
      elif [[ ${BACKENDS[$i]} == "SQL" || ${BACKENDS[$i]} == "JPA" ]]; then
        # Cycle through DB options for each test case
        db_index=$(( i % ${#DB_OPTIONS[@]} ))
        backend_detail="${DB_OPTIONS[$db_index]}"
      elif [[ ${BACKENDS[$i]} == "CACHE" ]]; then
        cache_index=$(( i % ${#CACHE_OPTIONS[@]} ))
        backend_detail="${CACHE_OPTIONS[$cache_index]}"
      elif [[ ${BACKENDS[$i]} == "LANGCHAIN4JAGENT" ]]; then
        agent_index=$(( i % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
        backend_detail="${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}"
      elif [[ ${BACKENDS[$i]} == "LANGCHAIN4JEMBEDDING" ]]; then
        embedding_index=$(( i % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
        backend_detail="${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}"
      else
        # Map CSV formats to standard formats for backends
        backend_content_type=$(map_csv_to_standard "$content_type")
        backend_detail="$backend_content_type"
      fi

      # Backend operations - include all operations this backend supports
      # If interface has CRB, make sure to include CRO in backend
      backend_ops_list=()
      for op in "${valid_ops[@]}"; do
        if [[ "$op" != "CRB" ]] && is_operation_allowed_for_backend "$op" "${BACKENDS[$i]}"; then
          backend_ops_list+=("$op")
        fi
      done

      # If any interface has CRB, add CRO to backend operations if supported
      if [[ "$interface_ops_str" == *"CRB"* ]] && is_operation_allowed_for_backend "CRO" "${BACKENDS[$i]}" && ! [[ " ${backend_ops_list[@]} " =~ " CRO " ]]; then
        backend_ops_list+=("CRO")
      fi

      backend_ops=$(join_by "-" "${backend_ops_list[@]}")

      # Create the command - compact format
      cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=$all_interfaces -DinterfacesDetails=$interface_details -DinterfacesOperations=$interface_ops_str -Dbackends=${BACKENDS[$i]} -DbackendsDetails=$backend_detail -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

      # Write to file
      echo "$cmd" > "scenario3/generated_scripts/scenario3_${BACKENDS[$i]}_${content_type}_${counter}.sh"
      chmod +x "scenario3/generated_scripts/scenario3_${BACKENDS[$i]}_${content_type}_${counter}.sh"

      # Create formatted command with line breaks
      formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$all_interfaces \\
  -DinterfacesDetails=$interface_details \\
  -DinterfacesOperations=$interface_ops_str \\
  -Dbackends=${BACKENDS[$i]} \\
  -DbackendsDetails=$backend_detail \\
  -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

      # Write formatted command to file
      echo "$formatted_cmd" > "scenario3/formatted_scripts/scenario3_${BACKENDS[$i]}_${content_type}_${counter}.sh"
      chmod +x "scenario3/formatted_scripts/scenario3_${BACKENDS[$i]}_${content_type}_${counter}.sh"

      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))

      # Kafka+AVRO → parallel SR variant (Kafka can be on either side here)
      if maybe_emit_sr "scenario3" "scenario3_${BACKENDS[$i]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                       "$all_interfaces" "$interface_details" "$interface_ops_str" \
                       "${BACKENDS[$i]}" "$backend_detail" "$backend_ops"; then
        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      fi
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 3"

# SCENARIO 4: All interfaces one operation, one backend one operation one detail
scenario_counter=0
echo "Generating Scenario 4: All interfaces one operation, one backend one operation one detail"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#OPERATIONS[@]}; i++)); do
    # Check which interfaces can use this operation
    valid_interfaces=()
    valid_interface_details=()

    for ((k=0; k<${#INTERFACES[@]}; k++)); do
      interface="${INTERFACES[$k]}"

      # Skip if operation is not allowed for this interface
      if ! is_operation_allowed_for_interface "${OPERATIONS[$i]}" "$interface"; then
        continue
      fi

      valid_interfaces+=("$interface")

      # Add appropriate interface detail
      if [[ $interface == "SQL" || $interface == "JPA" ]]; then
        valid_interface_details+=("${DB_OPTIONS[0]}-CONTENT_TYPE_PLACEHOLDER")
      elif [[ $interface == "SOAP" ]]; then
        valid_interface_details+=("SOAP")
      elif [[ $interface == "MCP" ]]; then
        valid_interface_details+=("MCP")
      elif [[ $interface == "GRAPHQL" ]]; then
        valid_interface_details+=("GRAPHQL")
      elif [[ $interface == "GRPC" ]]; then
        valid_interface_details+=("GRPC")
      elif [[ $interface == "FILE" || $interface == "AWSS3" || $interface == "FTP" || $interface == "SFTP" ]]; then
        # For FILE/AWSS3, just use the content type placeholder directly
        valid_interface_details+=("CONTENT_TYPE_PLACEHOLDER")
      else
        # Standard content type for REST, JMS, KAFKA, AMQP, WEBSOCKET, MQTT, RABBITMQ, AWSSQS, CASSANDRA, MONGODB, AWSDYNAMODB
        valid_interface_details+=("CONTENT_TYPE_PLACEHOLDER")
      fi
    done

    # Skip if no interfaces support this operation
    if [[ ${#valid_interfaces[@]} -eq 0 ]]; then
      continue
    fi

    for ((j=0; j<${#BACKENDS[@]}; j++)); do
      # Special case for CRB operation
      if [[ "${OPERATIONS[$i]}" == "CRB" ]]; then
        # For CRB, we need CRO in backend - check if backend supports CRO
        if ! is_operation_allowed_for_backend "CRO" "${BACKENDS[$j]}"; then
          continue
        fi
        # Will use CRO for backend
        backend_op="CRO"
      else
        # Normal case - check if backend supports the operation
        if ! is_operation_allowed_for_backend "${OPERATIONS[$i]}" "${BACKENDS[$j]}"; then
          continue
        fi
        backend_op="${OPERATIONS[$i]}"
      fi

      # Select content types based on backend
      if is_text_only "${BACKENDS[$j]}"; then
        current_backend_content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
      else
        current_backend_content_types=("${CONTENT_TYPES[@]}")
      fi

      for content_type in "${current_backend_content_types[@]}"; do
        # Create artifact ID
        artifact_id="camelbee-s4-$(framework_lower "$framework")-${OPERATIONS[$i]}-${BACKENDS[$j]}-$content_type-$(( counter + 1 ))"

        # Replace content type placeholder in interface details
        interface_details=()
        for detail in "${valid_interface_details[@]}"; do
          interface_details+=("${detail//CONTENT_TYPE_PLACEHOLDER/$content_type}")
        done

        interface_details_str=$(join_by "," "${interface_details[@]}")
        all_interfaces=$(join_by "," "${valid_interfaces[@]}")

        # Prepare backend detail and operation
        if [[ ${BACKENDS[$j]} == "SOAP" ]]; then
          backend_detail="SOAP"
        elif [[ ${BACKENDS[$j]} == "GRPC" ]]; then
          backend_detail="GRPC"
        elif [[ ${BACKENDS[$j]} == "MOCK" ]]; then
          backend_detail="MOCK"
        elif is_text_only "${BACKENDS[$j]}"; then
          # AWSSQS and AWSSNS only support JSON and XML
          backend_detail="$(get_text_only_backend_detail "$content_type")"
        elif [[ ${BACKENDS[$j]} == "SQL" || ${BACKENDS[$j]} == "JPA" ]]; then
          # Use different DB option for each combination of operation and backend
          db_index=$(( (i+j) % ${#DB_OPTIONS[@]} ))
          backend_detail="${DB_OPTIONS[$db_index]}"
        elif [[ ${BACKENDS[$j]} == "CACHE" ]]; then
          cache_index=$(( (i+j) % ${#CACHE_OPTIONS[@]} ))
          backend_detail="${CACHE_OPTIONS[$cache_index]}"
        elif [[ ${BACKENDS[$j]} == "LANGCHAIN4JAGENT" ]]; then
          agent_index=$(( (i+j) % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
          backend_detail="${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}"
        elif [[ ${BACKENDS[$j]} == "LANGCHAIN4JEMBEDDING" ]]; then
          embedding_index=$(( (i+j) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
          backend_detail="${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}"
        else
          # Map CSV formats to standard formats for backends
          backend_content_type=$(map_csv_to_standard "$content_type")
          backend_detail="$backend_content_type"
        fi

        # Interface operations - all interfaces use the same operation
        interface_ops=""
        for ((k=0; k<${#valid_interfaces[@]}; k++)); do
          if [[ $k -gt 0 ]]; then
            interface_ops="$interface_ops,"
          fi
          interface_ops="$interface_ops${OPERATIONS[$i]}"
        done

        # Create the command - compact format
        cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=$all_interfaces -DinterfacesDetails=$interface_details_str -DinterfacesOperations=$interface_ops -Dbackends=${BACKENDS[$j]} -DbackendsDetails=$backend_detail -DbackendsOperations=$backend_op > results/${artifact_id}.log 2>&1"

        # Write to file
        echo "$cmd" > "scenario4/generated_scripts/scenario4_${OPERATIONS[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario4/generated_scripts/scenario4_${OPERATIONS[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"

        # Create formatted command with line breaks
        formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$all_interfaces \\
  -DinterfacesDetails=$interface_details_str \\
  -DinterfacesOperations=$interface_ops \\
  -Dbackends=${BACKENDS[$j]} \\
  -DbackendsDetails=$backend_detail \\
  -DbackendsOperations=$backend_op > results/${artifact_id}.log 2>&1"

        # Write formatted command to file
        echo "$formatted_cmd" > "scenario4/formatted_scripts/scenario4_${OPERATIONS[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario4/formatted_scripts/scenario4_${OPERATIONS[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"

        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))

        # Kafka+AVRO → parallel SR variant
        if maybe_emit_sr "scenario4" "scenario4_${OPERATIONS[$i]}_${BACKENDS[$j]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                         "$all_interfaces" "$interface_details_str" "$interface_ops" \
                         "${BACKENDS[$j]}" "$backend_detail" "$backend_op"; then
          counter=$((counter + 1))
          scenario_counter=$((scenario_counter + 1))
        fi
      done
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 4"

# SCENARIO 5: One interface, one backend, all operations, all available content types
scenario_counter=0
echo "Generating Scenario 5: One interface, one backend, all operations, all available content types"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    # For each interface, get the operations it supports
    valid_interface_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "${INTERFACES[$i]}"; then
        valid_interface_ops+=("$op")
      fi
    done

    # Skip if no operations are allowed for this interface
    if [[ ${#valid_interface_ops[@]} -eq 0 ]]; then
      continue
    fi

    # Get all valid backend operations for each backend
    for ((j=0; j<${#BACKENDS[@]}; j++)); do
      valid_backend_ops=()
      for op in "${OPERATIONS[@]}"; do
        if is_operation_allowed_for_backend "$op" "${BACKENDS[$j]}"; then
          valid_backend_ops+=("$op")
        fi
      done

      # Skip if no operations are allowed for this backend
      if [[ ${#valid_backend_ops[@]} -eq 0 ]]; then
        continue
      fi

      # Find operations compatible between interface and backend
      compatible_interface_ops=()
      compatible_backend_ops=()

      # First check standard operations (excluding CRB special case)
      for interface_op in "${valid_interface_ops[@]}"; do
        if [[ "$interface_op" != "CRB" ]]; then
          for backend_op in "${valid_backend_ops[@]}"; do
            if [[ "$interface_op" == "$backend_op" ]]; then
              compatible_interface_ops+=("$interface_op")
              compatible_backend_ops+=("$backend_op")
              break
            fi
          done
        fi
      done

      # Check for CRB->CRO special case
      if [[ " ${valid_interface_ops[@]} " =~ " CRB " ]] && [[ " ${valid_backend_ops[@]} " =~ " CRO " ]]; then
        compatible_interface_ops+=("CRB")
        if [[ ! " ${compatible_backend_ops[@]} " =~ " CRO " ]]; then
          compatible_backend_ops+=("CRO")
        fi
      fi

      # Skip if no compatible operations
      if [[ ${#compatible_interface_ops[@]} -eq 0 ]]; then
        continue
      fi

      # Select appropriate content types based on interface AND backend
      # Use the most restrictive set that satisfies both
      if is_text_only "${INTERFACES[$i]}" || is_text_only "${BACKENDS[$j]}"; then
        # Text-only interface or backend (AWSSQS, AWSSNS) - only JSON and XML
        current_interface_content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
      elif [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
        # For FILE/AWSS3 interfaces, use FILE_CONTENT_TYPES
        current_interface_content_types=("${FILE_CONTENT_TYPES[@]}")
      else
        # For other interfaces, use standard CONTENT_TYPES
        current_interface_content_types=("${CONTENT_TYPES[@]}")
      fi

      # Generate combinations for each content type
      for content_type in "${current_interface_content_types[@]}"; do
        # Create artifact ID
        artifact_id="camelbee-s5-$(framework_lower "$framework")-${INTERFACES[$i]}-${BACKENDS[$j]}-$content_type-$(( counter + 1 ))"

        # Prepare interface details based on content type
        if [[ ${INTERFACES[$i]} == "SQL" || ${INTERFACES[$i]} == "JPA" ]]; then
          # For SQL/JPA, prepend database option
          interface_detail="${DB_OPTIONS[0]}-$content_type"
        elif [[ ${INTERFACES[$i]} == "SOAP" ]]; then
          # For SOAP, use SOAP
          interface_detail="SOAP"
        elif [[ ${INTERFACES[$i]} == "MCP" ]]; then
          # For MCP, use MCP
          interface_detail="MCP"
        elif [[ ${INTERFACES[$i]} == "GRAPHQL" ]]; then
          # For GRAPHQL, use GRAPHQL
          interface_detail="GRAPHQL"
        elif [[ ${INTERFACES[$i]} == "GRPC" ]]; then
          # For GRPC, use GRPC
          interface_detail="GRPC"
        elif [[ ${INTERFACES[$i]} == "FILE" ]]; then
          # For FILE, just use the content type directly
          interface_detail="$content_type"
        else
          # For others, use content type
          interface_detail="$content_type"
        fi

        # Get all operations that both the interface and backend support
        interface_ops=$(join_by "-" "${compatible_interface_ops[@]}")
        backend_ops=$(join_by "-" "${compatible_backend_ops[@]}")

        # Prepare backend details
        if [[ ${BACKENDS[$j]} == "SOAP" ]]; then
          backend_detail="SOAP"
        elif [[ ${BACKENDS[$j]} == "GRPC" ]]; then
          backend_detail="GRPC"
        elif [[ ${BACKENDS[$j]} == "MOCK" ]]; then
          backend_detail="MOCK"
        elif is_text_only "${BACKENDS[$j]}"; then
          # AWSSQS and AWSSNS only support JSON and XML
          backend_detail="$(get_text_only_backend_detail "$content_type")"
        elif [[ ${BACKENDS[$j]} == "SQL" || ${BACKENDS[$j]} == "JPA" ]]; then
          # Use a database option
          db_index=$(( (i+j) % ${#DB_OPTIONS[@]} ))
          backend_detail="${DB_OPTIONS[$db_index]}"
        elif [[ ${BACKENDS[$j]} == "CACHE" ]]; then
          cache_index=$(( (i+j) % ${#CACHE_OPTIONS[@]} ))
          backend_detail="${CACHE_OPTIONS[$cache_index]}"
        elif [[ ${BACKENDS[$j]} == "LANGCHAIN4JAGENT" ]]; then
          agent_index=$(( (i+j) % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
          backend_detail="${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}"
        elif [[ ${BACKENDS[$j]} == "LANGCHAIN4JEMBEDDING" ]]; then
          embedding_index=$(( (i+j) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
          backend_detail="${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}"
        else
          # Map CSV formats to standard formats for backends
          backend_content_type=$(map_csv_to_standard "$content_type")
          backend_detail="$backend_content_type"
        fi

        # Create the command - compact format
        cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=${INTERFACES[$i]} -DinterfacesDetails=$interface_detail -DinterfacesOperations=$interface_ops -Dbackends=${BACKENDS[$j]} -DbackendsDetails=$backend_detail -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

        # Write to file
        echo "$cmd" > "scenario5/generated_scripts/scenario5_${INTERFACES[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario5/generated_scripts/scenario5_${INTERFACES[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"

        # Create formatted command with line breaks
        formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=${INTERFACES[$i]} \\
  -DinterfacesDetails=$interface_detail \\
  -DinterfacesOperations=$interface_ops \\
  -Dbackends=${BACKENDS[$j]} \\
  -DbackendsDetails=$backend_detail \\
  -DbackendsOperations=$backend_ops > results/${artifact_id}.log 2>&1"

        # Write formatted command to file
        echo "$formatted_cmd" > "scenario5/formatted_scripts/scenario5_${INTERFACES[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"
        chmod +x "scenario5/formatted_scripts/scenario5_${INTERFACES[$i]}_${BACKENDS[$j]}_${content_type}_${counter}.sh"

        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))

        # Kafka+AVRO → parallel SR variant (Kafka can be interface or backend)
        if maybe_emit_sr "scenario5" "scenario5_${INTERFACES[$i]}_${BACKENDS[$j]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                         "${INTERFACES[$i]}" "$interface_detail" "$interface_ops" \
                         "${BACKENDS[$j]}" "$backend_detail" "$backend_ops"; then
          counter=$((counter + 1))
          scenario_counter=$((scenario_counter + 1))
        fi
      done
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 5"

# SCENARIO 6: One interface, one operation, one backend, one operation, one content type (each content type separate)
scenario_counter=0
echo "Generating Scenario 6: One interface, one operation, one backend, one operation, all content types separately"
for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    for ((j=0; j<${#OPERATIONS[@]}; j++)); do
      # Skip if operation is not allowed for this interface
      if ! is_operation_allowed_for_interface "${OPERATIONS[$j]}" "${INTERFACES[$i]}"; then
        continue
      fi

      for ((k=0; k<${#BACKENDS[@]}; k++)); do
        # Special case for CRB operation
        if [[ "${OPERATIONS[$j]}" == "CRB" ]]; then
          # For CRB, we need CRO in backend - check if backend supports CRO
          if ! is_operation_allowed_for_backend "CRO" "${BACKENDS[$k]}"; then
            continue
          fi
          # Will use CRO for backend
          backend_op="CRO"
        else
          # Normal case - check if backend supports the operation
          if ! is_operation_allowed_for_backend "${OPERATIONS[$j]}" "${BACKENDS[$k]}"; then
            continue
          fi
          backend_op="${OPERATIONS[$j]}"
        fi

        # Select appropriate content types based on interface AND backend
        if is_text_only "${INTERFACES[$i]}" || is_text_only "${BACKENDS[$k]}"; then
          # Text-only interface or backend (AWSSQS, AWSSNS) - only JSON and XML
          content_types=("${TEXT_ONLY_CONTENT_TYPES[@]}")
        elif [[ ${INTERFACES[$i]} == "FILE" || ${INTERFACES[$i]} == "AWSS3" || ${INTERFACES[$i]} == "FTP" || ${INTERFACES[$i]} == "SFTP" ]]; then
          # For FILE/AWSS3 interfaces, use FILE_CONTENT_TYPES
          content_types=("${FILE_CONTENT_TYPES[@]}")
        else
          # For other interfaces, use standard CONTENT_TYPES
          content_types=("${CONTENT_TYPES[@]}")
        fi

        # Test each content type separately
        for content_type in "${content_types[@]}"; do
          # Create artifact ID
          artifact_id="camelbee-s6-$(framework_lower "$framework")-${INTERFACES[$i]}-${OPERATIONS[$j]}-${BACKENDS[$k]}-$content_type-$(( counter + 1 ))"

          # Prepare interface details based on content type
          if [[ ${INTERFACES[$i]} == "SQL" || ${INTERFACES[$i]} == "JPA" ]]; then
            interface_detail="${DB_OPTIONS[0]}-$content_type"
          elif [[ ${INTERFACES[$i]} == "SOAP" ]]; then
            interface_detail="SOAP"
          elif [[ ${INTERFACES[$i]} == "MCP" ]]; then
            interface_detail="MCP"
          elif [[ ${INTERFACES[$i]} == "GRAPHQL" ]]; then
            interface_detail="GRAPHQL"
          elif [[ ${INTERFACES[$i]} == "GRPC" ]]; then
            interface_detail="GRPC"
          elif [[ ${INTERFACES[$i]} == "FILE" ]]; then
            interface_detail="$content_type"
          else
            interface_detail="$content_type"
          fi

          # Prepare backend details
          if [[ ${BACKENDS[$k]} == "SOAP" ]]; then
            backend_detail="SOAP"
          elif [[ ${BACKENDS[$k]} == "GRPC" ]]; then
            backend_detail="GRPC"
          elif [[ ${BACKENDS[$k]} == "MOCK" ]]; then
            backend_detail="MOCK"
          elif is_text_only "${BACKENDS[$k]}"; then
            # AWSSQS and AWSSNS only support JSON and XML
            backend_detail="$(get_text_only_backend_detail "$content_type")"
          elif [[ ${BACKENDS[$k]} == "SQL" || ${BACKENDS[$k]} == "JPA" ]]; then
            db_index=$(( (i+j+k) % ${#DB_OPTIONS[@]} ))
            backend_detail="${DB_OPTIONS[$db_index]}"
          elif [[ ${BACKENDS[$k]} == "CACHE" ]]; then
            cache_index=$(( (i+j+k) % ${#CACHE_OPTIONS[@]} ))
            backend_detail="${CACHE_OPTIONS[$cache_index]}"
          elif [[ ${BACKENDS[$k]} == "LANGCHAIN4JAGENT" ]]; then
            agent_index=$(( (i+j+k) % ${#LANGCHAIN4JAGENT_OPTIONS[@]} ))
            backend_detail="${LANGCHAIN4JAGENT_OPTIONS[$agent_index]}"
          elif [[ ${BACKENDS[$k]} == "LANGCHAIN4JEMBEDDING" ]]; then
            embedding_index=$(( (i+j+k) % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]} ))
            backend_detail="${LANGCHAIN4JEMBEDDING_OPTIONS[$embedding_index]}"
          else
            # Map CSV formats to standard formats for backends
            backend_content_type=$(map_csv_to_standard "$content_type")
            backend_detail="$backend_content_type"
          fi

          # Create the command - compact format
          cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=${INTERFACES[$i]} -DinterfacesDetails=$interface_detail -DinterfacesOperations=${OPERATIONS[$j]} -Dbackends=${BACKENDS[$k]} -DbackendsDetails=$backend_detail -DbackendsOperations=$backend_op > results/${artifact_id}.log 2>&1"

          # Write to file
          echo "$cmd" > "scenario6/generated_scripts/scenario6_${INTERFACES[$i]}_${OPERATIONS[$j]}_${BACKENDS[$k]}_${content_type}_${counter}.sh"
          chmod +x "scenario6/generated_scripts/scenario6_${INTERFACES[$i]}_${OPERATIONS[$j]}_${BACKENDS[$k]}_${content_type}_${counter}.sh"

          # Create formatted command with line breaks
          formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=${INTERFACES[$i]} \\
  -DinterfacesDetails=$interface_detail \\
  -DinterfacesOperations=${OPERATIONS[$j]} \\
  -Dbackends=${BACKENDS[$k]} \\
  -DbackendsDetails=$backend_detail \\
  -DbackendsOperations=$backend_op > results/${artifact_id}.log 2>&1"

          # Write formatted command to file
          echo "$formatted_cmd" > "scenario6/formatted_scripts/scenario6_${INTERFACES[$i]}_${OPERATIONS[$j]}_${BACKENDS[$k]}_${content_type}_${counter}.sh"
          chmod +x "scenario6/formatted_scripts/scenario6_${INTERFACES[$i]}_${OPERATIONS[$j]}_${BACKENDS[$k]}_${content_type}_${counter}.sh"

          counter=$((counter + 1))
          scenario_counter=$((scenario_counter + 1))

          # Kafka+AVRO → parallel SR variant
          if maybe_emit_sr "scenario6" "scenario6_${INTERFACES[$i]}_${OPERATIONS[$j]}_${BACKENDS[$k]}_${content_type}_${counter}" "$artifact_id" "$framework" \
                           "${INTERFACES[$i]}" "$interface_detail" "${OPERATIONS[$j]}" \
                           "${BACKENDS[$k]}" "$backend_detail" "$backend_op"; then
            counter=$((counter + 1))
            scenario_counter=$((scenario_counter + 1))
          fi
        done
      done
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 6"

# SCENARIO 7: Kitchen sink - ALL interfaces + ALL backends + ALL operations + OAuth + mixed DB vendors + multi-detail
# Quick smoke test (compile + unit tests only via standard run_and_test.sh)
scenario_counter=0
echo "Generating Scenario 7: Kitchen sink - all interfaces, all backends, all operations, with OAuth and multi-detail"

# Define kitchen sink interface details (with OAuth for REST, GRAPHQL, MCP, WEBSOCKET)
# Each interface gets ALL its supported content types in one detail string
KITCHEN_SINK_INTERFACE_DETAILS=(
  "OAUTH_K-AVRO-JSON-PROTO-XML"  # REST (with OAuth)
  "SOAP"                          # SOAP
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # FILE (all formats)
  "AVRO-JSON-PROTO-XML"           # JMS
  "AVRO-JSON-PROTO-XML"           # KAFKA
  "POSTGRESQL-AVRO-JSON-PROTO-XML"  # SQL (PostgreSQL)
  "ORACLE-AVRO-JSON-PROTO-XML"     # JPA (Oracle - different from SQL)
  "AVRO-JSON-PROTO-XML"           # AMQP
  "OAUTH_K-MCP"                   # MCP (with OAuth)
  "OAUTH_K-GRAPHQL"               # GRAPHQL (with OAuth)
  "OAUTH_K-XML"                   # WEBSOCKET (with OAuth)
  "GRPC"                          # GRPC
  "AVRO-JSON-PROTO-XML"           # MQTT
  "AVRO-JSON-PROTO-XML"           # RABBITMQ
  "JSON-XML"                      # AWSSQS (text-only)
  "AVRO-JSON-PROTO-XML"           # CASSANDRA
  "AVRO-JSON-PROTO-XML"           # MONGODB
  "AVRO-JSON-PROTO-XML"           # AWSDYNAMODB
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # AWSS3 (all formats like FILE)
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # FTP (all formats like FILE)
  "AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA"  # SFTP (all formats like FILE)
)

# Kitchen sink backend details (mixed content types and DB vendors)
KITCHEN_SINK_BACKEND_DETAILS=(
  "JSON"        # REST
  "SOAP"        # SOAP
  "AVRO"        # FILE
  "AVRO"        # JMS
  "PROTO"       # KAFKA
  "POSTGRESQL"  # SQL (same as SQL interface)
  "ORACLE"      # JPA (same as JPA interface)
  "XML"         # AMQP
  "GRPC"        # GRPC (no OAuth — GRPC routes have no OAUTH handling; the token only mis-triggers OAuth docs/compose conditionals)
  "MOCK"        # MOCK
  "JSON"        # MQTT
  "JSON"        # RABBITMQ
  "JSON"        # AWSSQS
  "JSON"        # CASSANDRA
  "JSON"        # MONGODB
  "JSON"        # AWSDYNAMODB
  "JSON"        # AWSS3
  "JSON"        # AWSSNS
  "INFINISPAN"  # CACHE
  "AVRO"        # FTP
  "AVRO"        # SFTP
  "OPENAI-MCP"  # LANGCHAIN4JAGENT (with MCP tool-calling)
  "QDRANT"      # LANGCHAIN4JEMBEDDING
)

for framework in "${FRAMEWORKS[@]}"; do
  artifact_id="camelbee-s7-$(framework_lower "$framework")-kitchen-sink-$(( counter + 1 ))"

  # Build interface list, details, and operations
  all_interfaces=$(join_by "," "${INTERFACES[@]}")
  all_interface_details=$(join_by "," "${KITCHEN_SINK_INTERFACE_DETAILS[@]}")

  # Build interface operations - each interface gets all its allowed operations
  interface_ops_array=()
  for interface in "${INTERFACES[@]}"; do
    valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "$interface"; then
        valid_ops+=("$op")
      fi
    done
    interface_ops_array+=("$(join_by "-" "${valid_ops[@]}")")
  done
  all_interface_ops=$(join_by "," "${interface_ops_array[@]}")

  # Build backend list, details, and operations
  all_backends=$(join_by "," "${BACKENDS[@]}")
  all_backend_details=$(join_by "," "${KITCHEN_SINK_BACKEND_DETAILS[@]}")

  # Build backend operations - each backend gets all its allowed operations
  backend_ops_array=()
  for backend in "${BACKENDS[@]}"; do
    valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_backend "$op" "$backend"; then
        valid_ops+=("$op")
      fi
    done
    backend_ops_array+=("$(join_by "-" "${valid_ops[@]}")")
  done
  all_backend_ops=$(join_by "," "${backend_ops_array[@]}")

  # Create the command - compact format
  cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=$all_interfaces -DinterfacesDetails=$all_interface_details -DinterfacesOperations=$all_interface_ops -Dbackends=$all_backends -DbackendsDetails=$all_backend_details -DbackendsOperations=$all_backend_ops > results/${artifact_id}.log 2>&1"

  # Write to file
  echo "$cmd" > "scenario7/generated_scripts/scenario7_${framework}_kitchen_sink_${counter}.sh"
  chmod +x "scenario7/generated_scripts/scenario7_${framework}_kitchen_sink_${counter}.sh"

  # Create formatted command with line breaks
  formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$all_interfaces \\
  -DinterfacesDetails=$all_interface_details \\
  -DinterfacesOperations=$all_interface_ops \\
  -Dbackends=$all_backends \\
  -DbackendsDetails=$all_backend_details \\
  -DbackendsOperations=$all_backend_ops > results/${artifact_id}.log 2>&1"

  # Write formatted command to file
  echo "$formatted_cmd" > "scenario7/formatted_scripts/scenario7_${framework}_kitchen_sink_${counter}.sh"
  chmod +x "scenario7/formatted_scripts/scenario7_${framework}_kitchen_sink_${counter}.sh"

  counter=$((counter + 1))
  scenario_counter=$((scenario_counter + 1))

  # Kafka+AVRO → parallel SR variant (kitchen sink Kafka detail contains AVRO)
  if maybe_emit_sr "scenario7" "scenario7_${framework}_kitchen_sink_${counter}" "$artifact_id" "$framework" \
                   "$all_interfaces" "$all_interface_details" "$all_interface_ops" \
                   "$all_backends" "$all_backend_details" "$all_backend_ops"; then
    counter=$((counter + 1))
    scenario_counter=$((scenario_counter + 1))
  fi
done
echo "Generated $scenario_counter combinations for Scenario 7"

# SCENARIO 8: REST interface → single backend, one microservice per backend × content-type / DB-vendor
# Tests each backend in isolation with REST as the only interface (no OAuth).
# REST interface always uses JSON content type (scenario 9 tests REST with different content types).
# Uses run_and_test_full.sh which also runs integration and blackbox tests.
scenario_counter=0
echo "Generating Scenario 8: REST to single backend — one microservice per backend × content-type/DB-vendor"

# Helper: get possible detail variants for a backend
get_backend_detail_variants() {
  local backend="$1"
  case "$backend" in
    "SOAP") echo "SOAP" ;;
    "GRPC") echo "GRPC" ;;
    "MOCK") echo "MOCK" ;;
    "SQL"|"JPA") echo "${DB_OPTIONS[*]}" ;;
    "AWSSQS"|"AWSSNS") echo "JSON XML" ;;
    "CACHE") echo "${CACHE_OPTIONS[*]}" ;;
    "LANGCHAIN4JAGENT") echo "${LANGCHAIN4JAGENT_OPTIONS[*]} OPENAI-MCP ANTHROPIC-MCP MISTRALAI-MCP OLLAMA-MCP" ;;
    "LANGCHAIN4JEMBEDDING") echo "${LANGCHAIN4JEMBEDDING_OPTIONS[*]}" ;;
    *) echo "JSON XML PROTO AVRO" ;;  # REST, FILE, FTP, SFTP, JMS, KAFKA, AMQP, MQTT, RABBITMQ, CASSANDRA, MONGODB, AWSDYNAMODB, AWSS3
  esac
}

# REST interface always uses JSON (scenario 9 covers REST content type variations)

for framework in "${FRAMEWORKS[@]}"; do
  for ((b=0; b<${#BACKENDS[@]}; b++)); do
    backend="${BACKENDS[$b]}"

    # Get backend's allowed operations
    backend_valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_backend "$op" "$backend"; then
        backend_valid_ops+=("$op")
      fi
    done

    # Skip if backend has no valid operations
    if [[ ${#backend_valid_ops[@]} -eq 0 ]]; then
      continue
    fi

    backend_ops_str=$(join_by "-" "${backend_valid_ops[@]}")

    # Compute REST interface operations: backend ops that REST supports, plus CRB if backend has CRO
    rest_ops=()
    backend_has_cro=false
    for op in "${backend_valid_ops[@]}"; do
      if [[ "$op" == "CRO" ]]; then
        backend_has_cro=true
      fi
      if is_operation_allowed_for_interface "$op" "REST"; then
        rest_ops+=("$op")
      fi
    done
    # Add CRB for REST if backend has CRO
    if [[ "$backend_has_cro" == "true" ]]; then
      rest_ops+=("CRB")
    fi
    rest_ops_str=$(join_by "-" "${rest_ops[@]}")

    # Get detail variants for this backend
    read -ra detail_variants <<< "$(get_backend_detail_variants "$backend")"

    for detail in "${detail_variants[@]}"; do
      # REST always uses JSON content type
      rest_detail="JSON"

      # Build artifact ID
      detail_lower=$(echo "$detail" | tr '[:upper:]' '[:lower:]')
      backend_lower=$(echo "$backend" | tr '[:upper:]' '[:lower:]')
      artifact_id="camelbee-s8-$(framework_lower "$framework")-rest-to-${backend_lower}-${detail_lower}-$(( counter + 1 ))"

      # Create the command - compact format
      cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=REST -DinterfacesDetails=$rest_detail -DinterfacesOperations=$rest_ops_str -Dbackends=$backend -DbackendsDetails=$detail -DbackendsOperations=$backend_ops_str > results/${artifact_id}.log 2>&1"

      # Write to file
      echo "$cmd" > "scenario8/generated_scripts/scenario8_${framework}_rest_to_${backend_lower}_${detail_lower}_${counter}.sh"
      chmod +x "scenario8/generated_scripts/scenario8_${framework}_rest_to_${backend_lower}_${detail_lower}_${counter}.sh"

      # Create formatted command with line breaks
      formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=REST \\
  -DinterfacesDetails=$rest_detail \\
  -DinterfacesOperations=$rest_ops_str \\
  -Dbackends=$backend \\
  -DbackendsDetails=$detail \\
  -DbackendsOperations=$backend_ops_str > results/${artifact_id}.log 2>&1"

      # Write formatted command to file
      echo "$formatted_cmd" > "scenario8/formatted_scripts/scenario8_${framework}_rest_to_${backend_lower}_${detail_lower}_${counter}.sh"
      chmod +x "scenario8/formatted_scripts/scenario8_${framework}_rest_to_${backend_lower}_${detail_lower}_${counter}.sh"

      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))

      # Kafka+AVRO → parallel SR variant (Kafka backend with AVRO detail)
      if maybe_emit_sr "scenario8" "scenario8_${framework}_rest_to_${backend_lower}_${detail_lower}_${counter}" "$artifact_id" "$framework" \
                       "REST" "$rest_detail" "$rest_ops_str" \
                       "$backend" "$detail" "$backend_ops_str"; then
        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      fi
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 8"

# SCENARIO 9: Single interface → MOCK backend, one interface at a time with all detail variants
# Tests each interface in isolation with only MOCK backend.
# Iterates over content types, DB vendors (SQL/JPA), CSV formats (FILE/AWSS3), and OAuth variants.
# Uses run_and_test_full.sh which also runs integration and blackbox tests.
scenario_counter=0
echo "Generating Scenario 9: Single interface to MOCK backend — all content-type / DB-vendor / OAuth variants"

# Interfaces that support OAuth prefix
S9_OAUTH_INTERFACES=("REST" "GRAPHQL" "MCP" "WEBSOCKET")

s9_is_oauth_interface() {
  local iface="$1"
  for oi in "${S9_OAUTH_INTERFACES[@]}"; do
    if [[ "$iface" == "$oi" ]]; then
      return 0
    fi
  done
  return 1
}

# Get content type variants for an interface (without OAuth)
get_interface_content_variants() {
  local iface="$1"
  case "$iface" in
    "SOAP") echo "SOAP" ;;
    "GRPC") echo "GRPC" ;;
    "MCP") echo "MCP" ;;
    "GRAPHQL") echo "GRAPHQL" ;;
    "SQL")
      local variants=""
      for db in "${DB_OPTIONS[@]}"; do
        for ct in "${CONTENT_TYPES[@]}"; do
          if [[ -n "$variants" ]]; then variants+=" "; fi
          variants+="${db}-${ct}"
        done
      done
      echo "$variants"
      ;;
    "JPA")
      local variants=""
      for db in "${DB_OPTIONS[@]}"; do
        for ct in "${CONTENT_TYPES[@]}"; do
          if [[ -n "$variants" ]]; then variants+=" "; fi
          variants+="${db}-${ct}"
        done
      done
      echo "$variants"
      ;;
    "FILE"|"AWSS3"|"FTP"|"SFTP") echo "${FILE_CONTENT_TYPES[*]}" ;;
    "AWSSQS") echo "${TEXT_ONLY_CONTENT_TYPES[*]}" ;;
    *) echo "${CONTENT_TYPES[*]}" ;;  # REST, JMS, KAFKA, AMQP, WEBSOCKET, MQTT, RABBITMQ, CASSANDRA, MONGODB, AWSDYNAMODB
  esac
}

# Get OAuth detail prefix for an interface
get_oauth_detail() {
  local iface="$1"
  local detail="$2"
  case "$iface" in
    "GRAPHQL") echo "OAUTH_K-GRAPHQL" ;;
    "MCP") echo "OAUTH_K-MCP" ;;
    *) echo "OAUTH_K-${detail}" ;;  # REST, WEBSOCKET
  esac
}

for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    iface="${INTERFACES[$i]}"

    # Get interface's allowed operations
    iface_valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "$iface"; then
        iface_valid_ops+=("$op")
      fi
    done

    if [[ ${#iface_valid_ops[@]} -eq 0 ]]; then
      continue
    fi

    iface_ops_str=$(join_by "-" "${iface_valid_ops[@]}")

    # Compute MOCK backend operations: MOCK supports LSO, CRO, GEO, REO, UPO, DEO
    mock_ops=()
    for op in "${iface_valid_ops[@]}"; do
      if [[ "$op" != "CRB" ]] && is_operation_allowed_for_backend "$op" "MOCK"; then
        mock_ops+=("$op")
      fi
    done
    # Ensure CRO is in mock if interface has CRB
    if [[ "$iface_ops_str" == *"CRB"* ]]; then
      has_cro=false
      for mop in "${mock_ops[@]}"; do
        if [[ "$mop" == "CRO" ]]; then
          has_cro=true
          break
        fi
      done
      if [[ "$has_cro" == "false" ]]; then
        mock_ops+=("CRO")
      fi
    fi
    mock_ops_str=$(join_by "-" "${mock_ops[@]}")

    # Get content variants for this interface
    read -ra content_variants <<< "$(get_interface_content_variants "$iface")"

    # Generate without OAuth
    for detail in "${content_variants[@]}"; do
      detail_lower=$(echo "$detail" | tr '[:upper:]' '[:lower:]')
      iface_lower=$(echo "$iface" | tr '[:upper:]' '[:lower:]')
      artifact_id="camelbee-s9-$(framework_lower "$framework")-${iface_lower}-${detail_lower}-to-mock-$(( counter + 1 ))"

      cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=$iface -DinterfacesDetails=$detail -DinterfacesOperations=$iface_ops_str -Dbackends=MOCK -DbackendsDetails=MOCK -DbackendsOperations=$mock_ops_str > results/${artifact_id}.log 2>&1"

      echo "$cmd" > "scenario9/generated_scripts/scenario9_${framework}_${iface_lower}_${detail_lower}_to_mock_${counter}.sh"
      chmod +x "scenario9/generated_scripts/scenario9_${framework}_${iface_lower}_${detail_lower}_to_mock_${counter}.sh"

      formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$iface \\
  -DinterfacesDetails=$detail \\
  -DinterfacesOperations=$iface_ops_str \\
  -Dbackends=MOCK \\
  -DbackendsDetails=MOCK \\
  -DbackendsOperations=$mock_ops_str > results/${artifact_id}.log 2>&1"

      echo "$formatted_cmd" > "scenario9/formatted_scripts/scenario9_${framework}_${iface_lower}_${detail_lower}_to_mock_${counter}.sh"
      chmod +x "scenario9/formatted_scripts/scenario9_${framework}_${iface_lower}_${detail_lower}_to_mock_${counter}.sh"

      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))

      # Kafka+AVRO → parallel SR variant (Kafka interface with AVRO detail)
      if maybe_emit_sr "scenario9" "scenario9_${framework}_${iface_lower}_${detail_lower}_to_mock_${counter}" "$artifact_id" "$framework" \
                       "$iface" "$detail" "$iface_ops_str" \
                       "MOCK" "MOCK" "$mock_ops_str"; then
        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      fi
    done

    # Generate OAuth variants for interfaces that support it
    if s9_is_oauth_interface "$iface"; then
      for detail in "${content_variants[@]}"; do
        oauth_detail=$(get_oauth_detail "$iface" "$detail")

        detail_lower=$(echo "$detail" | tr '[:upper:]' '[:lower:]')
        iface_lower=$(echo "$iface" | tr '[:upper:]' '[:lower:]')
        artifact_id="camelbee-s9-$(framework_lower "$framework")-${iface_lower}-oauth-${detail_lower}-to-mock-$(( counter + 1 ))"

        cmd="cd generated_microservices && $BASE_CMD -DgroupId=$GROUP_ID -DartifactId=$artifact_id -Dversion=$VERSION -Dpackage=$PACKAGE -Dframework=$framework -DserviceName=$SERVICE_NAME -Dinterfaces=$iface -DinterfacesDetails=$oauth_detail -DinterfacesOperations=$iface_ops_str -Dbackends=MOCK -DbackendsDetails=MOCK -DbackendsOperations=$mock_ops_str > results/${artifact_id}.log 2>&1"

        echo "$cmd" > "scenario9/generated_scripts/scenario9_${framework}_${iface_lower}_oauth_${detail_lower}_to_mock_${counter}.sh"
        chmod +x "scenario9/generated_scripts/scenario9_${framework}_${iface_lower}_oauth_${detail_lower}_to_mock_${counter}.sh"

        formatted_cmd="cd generated_microservices && \\
$BASE_CMD \\
  -DgroupId=$GROUP_ID \\
  -DartifactId=$artifact_id \\
  -Dversion=$VERSION \\
  -Dpackage=$PACKAGE \\
  -Dframework=$framework \\
  -DserviceName=$SERVICE_NAME \\
  -Dinterfaces=$iface \\
  -DinterfacesDetails=$oauth_detail \\
  -DinterfacesOperations=$iface_ops_str \\
  -Dbackends=MOCK \\
  -DbackendsDetails=MOCK \\
  -DbackendsOperations=$mock_ops_str > results/${artifact_id}.log 2>&1"

        echo "$formatted_cmd" > "scenario9/formatted_scripts/scenario9_${framework}_${iface_lower}_oauth_${detail_lower}_to_mock_${counter}.sh"
        chmod +x "scenario9/formatted_scripts/scenario9_${framework}_${iface_lower}_oauth_${detail_lower}_to_mock_${counter}.sh"

        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      done
    fi
  done
done
echo "Generated $scenario_counter combinations for Scenario 9"

# SCENARIO 10: Sampled interface x backend 1x1 pairs beyond REST/MOCK — FULL tests
# Scenarios 1-7 only compile + unit test; the full-test scenarios 8/9 only ever
# pair REST x backend and interface x MOCK. This scenario guarantees every
# interface and every backend appears in at least one integration+blackbox-tested
# pairing beyond REST/MOCK. Uses run_and_test_full.sh (copied as run_and_test.sh).
scenario_counter=0
echo "Generating Scenario 10: sampled interface-to-backend pairs with FULL tests"

S10_INTERFACES=()
for iface in "${INTERFACES[@]}"; do
  [[ "$iface" == "REST" ]] || S10_INTERFACES+=("$iface")
done
S10_BACKENDS=()
for backend in "${BACKENDS[@]}"; do
  [[ "$backend" == "MOCK" ]] || S10_BACKENDS+=("$backend")
done

# Pair count = max(list sizes) so the shorter list wraps and both are fully covered
s10_pairs=${#S10_INTERFACES[@]}
if [[ ${#S10_BACKENDS[@]} -gt $s10_pairs ]]; then
  s10_pairs=${#S10_BACKENDS[@]}
fi

for framework in "${FRAMEWORKS[@]}"; do
  for ((k=0; k<s10_pairs; k++)); do
    iface="${S10_INTERFACES[$((k % ${#S10_INTERFACES[@]}))]}"
    # +2 offset avoids same-technology pairings like FTP interface x FTP backend
    backend="${S10_BACKENDS[$(((k + 2) % ${#S10_BACKENDS[@]}))]}"

    # Operations supported by the interface
    iface_valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "$iface"; then
        iface_valid_ops+=("$op")
      fi
    done

    # Operations supported by the backend
    backend_valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_backend "$op" "$backend"; then
        backend_valid_ops+=("$op")
      fi
    done

    # Compatible operations (same logic as scenario 5, incl. CRB->CRO)
    compatible_interface_ops=()
    compatible_backend_ops=()
    for interface_op in "${iface_valid_ops[@]}"; do
      if [[ "$interface_op" != "CRB" ]]; then
        for backend_op in "${backend_valid_ops[@]}"; do
          if [[ "$interface_op" == "$backend_op" ]]; then
            compatible_interface_ops+=("$interface_op")
            compatible_backend_ops+=("$backend_op")
            break
          fi
        done
      fi
    done
    if [[ " ${iface_valid_ops[@]} " =~ " CRB " ]] && [[ " ${backend_valid_ops[@]} " =~ " CRO " ]]; then
      compatible_interface_ops+=("CRB")
      if [[ ! " ${compatible_backend_ops[@]} " =~ " CRO " ]]; then
        compatible_backend_ops+=("CRO")
      fi
    fi

    # Skip if no compatible operations
    if [[ ${#compatible_interface_ops[@]} -eq 0 ]]; then
      continue
    fi

    interface_ops=$(join_by "-" "${compatible_interface_ops[@]}")
    backend_ops=$(join_by "-" "${compatible_backend_ops[@]}")

    # Content type: rotate, honoring text-only constraints
    if is_text_only "$iface" || is_text_only "$backend"; then
      content_type="${TEXT_ONLY_CONTENT_TYPES[$((k % ${#TEXT_ONLY_CONTENT_TYPES[@]}))]}"
    else
      content_type="${CONTENT_TYPES[$((k % ${#CONTENT_TYPES[@]}))]}"
    fi

    # Interface detail
    if [[ $iface == "SQL" || $iface == "JPA" ]]; then
      interface_detail="${DB_OPTIONS[$((k % ${#DB_OPTIONS[@]}))]}-$content_type"
    elif [[ $iface == "SOAP" ]]; then
      interface_detail="SOAP"
    elif [[ $iface == "MCP" ]]; then
      interface_detail="MCP"
    elif [[ $iface == "GRAPHQL" ]]; then
      interface_detail="GRAPHQL"
    elif [[ $iface == "GRPC" ]]; then
      interface_detail="GRPC"
    else
      interface_detail="$content_type"
    fi

    # Backend detail
    if [[ $backend == "SOAP" ]]; then
      backend_detail="SOAP"
    elif [[ $backend == "GRPC" ]]; then
      backend_detail="GRPC"
    elif is_text_only "$backend"; then
      backend_detail="$(get_text_only_backend_detail "$content_type")"
    elif [[ $backend == "SQL" || $backend == "JPA" ]]; then
      backend_detail="${DB_OPTIONS[$(((k + 1) % ${#DB_OPTIONS[@]}))]}"
    elif [[ $backend == "CACHE" ]]; then
      backend_detail="${CACHE_OPTIONS[$((k % ${#CACHE_OPTIONS[@]}))]}"
    elif [[ $backend == "LANGCHAIN4JAGENT" ]]; then
      backend_detail="${LANGCHAIN4JAGENT_OPTIONS[$((k % ${#LANGCHAIN4JAGENT_OPTIONS[@]}))]}"
    elif [[ $backend == "LANGCHAIN4JEMBEDDING" ]]; then
      backend_detail="${LANGCHAIN4JEMBEDDING_OPTIONS[$((k % ${#LANGCHAIN4JEMBEDDING_OPTIONS[@]}))]}"
    else
      backend_detail="$(map_csv_to_standard "$content_type")"
    fi

    iface_lower=$(echo "$iface" | tr '[:upper:]' '[:lower:]')
    backend_lower=$(echo "$backend" | tr '[:upper:]' '[:lower:]')
    s10_basename="scenario10_${framework}_${iface_lower}_to_${backend_lower}_${counter}"
    artifact_id="camelbee-s10-$(framework_lower "$framework")-${iface_lower}-to-${backend_lower}-$(( counter + 1 ))"

    write_scripts "scenario10" "$s10_basename" "$artifact_id" "$framework" \
                  "$iface" "$interface_detail" "$interface_ops" \
                  "$backend" "$backend_detail" "$backend_ops"

    counter=$((counter + 1))
    scenario_counter=$((scenario_counter + 1))

    # Kafka+AVRO -> parallel SR variant (Kafka can be on either side)
    if maybe_emit_sr "scenario10" "$s10_basename" "$artifact_id" "$framework" \
                     "$iface" "$interface_detail" "$interface_ops" \
                     "$backend" "$backend_detail" "$backend_ops"; then
      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))
    fi
  done
done
echo "Generated $scenario_counter combinations for Scenario 10"

# SCENARIO 11: Multi-format detail SUBSETS -> MOCK backend (compile + unit level)
# v1 only rendered single-format details (S1-S6, S8, S9) or the full format set
# (S7 kitchen sink). Intermediate subsets exercise Velocity conditionals that
# interact across format-set membership. Uses the standard run_and_test.sh.
scenario_counter=0
echo "Generating Scenario 11: multi-format detail subsets to MOCK backend"

S11_FORMAT_PAIRS=("JSON-XML" "AVRO-PROTO" "JSON-PROTO" "XML-AVRO" "JSON-AVRO" "XML-PROTO")
S11_FORMAT_TRIPLES=("AVRO-JSON-PROTO" "AVRO-JSON-XML" "AVRO-PROTO-XML" "JSON-PROTO-XML")
S11_CSV_MIX_PAIRS=("JSON-CSVJ" "XML-CSVX" "PROTO-CSVP" "AVRO-CSVA" "CSVJ-CSVX" "CSVP-CSVA")

# Interfaces with a fixed single detail token have no format subsets to test.
# WEBSOCKET is skipped too: its itest callTestRoute templates only render valid
# Java for ONE format (each format opens an `if (setTransactionId) {` closed
# once), so every multi-format subset fails impsort in the quality step. S9
# already covers WEBSOCKET one format per project. Remove this once the
# WebSocket itest templates are fixed (see CLAUDE.md, Scenario 12 notes).
s11_skip_interface() {
  case "$1" in
    "SOAP"|"MCP"|"GRAPHQL"|"GRPC"|"WEBSOCKET") return 0 ;;
    *) return 1 ;;
  esac
}

for framework in "${FRAMEWORKS[@]}"; do
  for ((i=0; i<${#INTERFACES[@]}; i++)); do
    iface="${INTERFACES[$i]}"
    if s11_skip_interface "$iface"; then
      continue
    fi

    # Interface ops + MOCK backend ops (same logic as scenario 9)
    iface_valid_ops=()
    for op in "${OPERATIONS[@]}"; do
      if is_operation_allowed_for_interface "$op" "$iface"; then
        iface_valid_ops+=("$op")
      fi
    done
    iface_ops_str=$(join_by "-" "${iface_valid_ops[@]}")

    mock_ops=()
    for op in "${iface_valid_ops[@]}"; do
      if [[ "$op" != "CRB" ]] && is_operation_allowed_for_backend "$op" "MOCK"; then
        mock_ops+=("$op")
      fi
    done
    if [[ "$iface_ops_str" == *"CRB"* ]] && ! [[ " ${mock_ops[@]} " =~ " CRO " ]]; then
      mock_ops+=("CRO")
    fi
    mock_ops_str=$(join_by "-" "${mock_ops[@]}")

    # Pick format subsets for this interface (rotating so all pairs/triples
    # are covered across the interface list)
    if is_text_only "$iface"; then
      # AWSSQS: JSON-XML is its only multi-format subset
      subsets=("JSON-XML")
    else
      subsets=(
        "${S11_FORMAT_PAIRS[$((i % 6))]}"
        "${S11_FORMAT_PAIRS[$(((i + 2) % 6))]}"
        "${S11_FORMAT_PAIRS[$(((i + 4) % 6))]}"
        "${S11_FORMAT_TRIPLES[$((i % 4))]}"
      )
      if [[ $iface == "FILE" || $iface == "AWSS3" || $iface == "FTP" || $iface == "SFTP" ]]; then
        subsets+=("${S11_CSV_MIX_PAIRS[$((i % 6))]}" "${S11_CSV_MIX_PAIRS[$(((i + 3) % 6))]}")
      fi
    fi

    for subset in "${subsets[@]}"; do
      if [[ $iface == "SQL" || $iface == "JPA" ]]; then
        detail="${DB_OPTIONS[$((i % ${#DB_OPTIONS[@]}))]}-${subset}"
      else
        detail="$subset"
      fi

      detail_lower=$(echo "$subset" | tr '[:upper:]' '[:lower:]')
      iface_lower=$(echo "$iface" | tr '[:upper:]' '[:lower:]')
      s11_basename="scenario11_${framework}_${iface_lower}_${detail_lower}_${counter}"
      artifact_id="camelbee-s11-$(framework_lower "$framework")-${iface_lower}-${detail_lower}-$(( counter + 1 ))"

      write_scripts "scenario11" "$s11_basename" "$artifact_id" "$framework" \
                    "$iface" "$detail" "$iface_ops_str" \
                    "MOCK" "MOCK" "$mock_ops_str"

      counter=$((counter + 1))
      scenario_counter=$((scenario_counter + 1))

      # Kafka+AVRO -> parallel SR variant
      if maybe_emit_sr "scenario11" "$s11_basename" "$artifact_id" "$framework" \
                       "$iface" "$detail" "$iface_ops_str" \
                       "MOCK" "MOCK" "$mock_ops_str"; then
        counter=$((counter + 1))
        scenario_counter=$((scenario_counter + 1))
      fi
    done
  done
done
echo "Generated $scenario_counter combinations for Scenario 11"

# SCENARIO 12: Client-returning interfaces -> JMS-only backend — FULL tests
# JMS is a fire-and-forget producer: the central route gets no order body back.
# Interfaces that hand a result to the caller (REST, SOAP, GRPC, MCP, WEBSOCKET,
# GRAPHQL) must still answer sensibly. quarkus-mcp-server 2.x NPEs on a null tool
# result, and no other full-test scenario pairs these interfaces with a no-body
# backend (S8 = REST only, S9 = MOCK which echoes an order). One project per
# framework, all six interfaces together. LSO/GEO are excluded: JMS cannot serve
# them. Uses run_and_test_full.sh (copied as run_and_test.sh).
scenario_counter=0
echo "Generating Scenario 12: client-returning interfaces -> JMS-only backend (FULL tests)"

S12_INTERFACES="REST,SOAP,MCP,GRAPHQL,WEBSOCKET,GRPC"
# WEBSOCKET is single-format (JSON): its itest callTestRoute templates only render
# valid Java for one format at a time (multi-format leaves unclosed blocks).
S12_INTERFACE_DETAILS="AVRO-JSON-PROTO-XML,SOAP,MCP,GRAPHQL,JSON,GRPC"
S12_OPS="CRO-CRB-REO-UPO-DEO"
# One op string per interface (6) — count must match S12_INTERFACES
S12_INTERFACE_OPS="$S12_OPS,$S12_OPS,$S12_OPS,$S12_OPS,$S12_OPS,$S12_OPS"

for framework in "${FRAMEWORKS[@]}"; do
  artifact_id="camelbee-s12-$(framework_lower "$framework")-clientreturn-jms-$(( counter + 1 ))"
  s12_basename="scenario12_${framework}_clientreturn_jms_${counter}"

  write_scripts "scenario12" "$s12_basename" "$artifact_id" "$framework" \
                "$S12_INTERFACES" "$S12_INTERFACE_DETAILS" "$S12_INTERFACE_OPS" \
                "JMS" "AVRO" "$S12_OPS"

  counter=$((counter + 1))
  scenario_counter=$((scenario_counter + 1))
done
echo "Generated $scenario_counter combinations for Scenario 12"

echo "Total generated combinations: $counter"

echo ""
echo "Scripts generated in self-contained scenario folders:"
for s in 1 2 3 4 5 6 7 8 9 10 11 12; do
  script_count=$(find "scenario${s}/generated_scripts" -name '*.sh' 2>/dev/null | wc -l)
  if [ "$s" -eq 8 ] || [ "$s" -eq 9 ] || [ "$s" -eq 10 ] || [ "$s" -eq 12 ]; then
    echo "  scenario${s}/: $script_count scripts (FULL: integration + blackbox tests)"
  else
    echo "  scenario${s}/: $script_count scripts"
  fi
done
echo ""
echo "To run scenarios 1-7 in parallel (compile + unit tests only):"
echo "  ./run_parallel_scenarios.sh"
echo ""
echo "To run scenarios 8, 9 or 10 separately (full integration + blackbox tests):"
echo "  cd scenario8 && bash run_and_test.sh   # REST -> each backend detail variant"
echo "  cd scenario9 && bash run_and_test.sh   # each interface variant -> MOCK"
echo "  cd scenario10 && bash run_and_test.sh  # sampled interface x backend pairs"
echo "  cd scenario12 && bash run_and_test.sh  # REST/SOAP/MCP/GRAPHQL/WEBSOCKET/GRPC -> JMS only"
echo ""
echo "To run scenario 11 (compile + unit tests only):"
echo "  cd scenario11 && bash run_and_test.sh"
echo ""
echo "To run a single scenario:"
echo "  cd scenario{N} && bash run_and_test.sh"