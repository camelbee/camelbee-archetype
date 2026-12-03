#!/bin/bash
# Quick validation: install the archetype once, then generate a maximal project for
# BOTH frameworks (SpringBoot + Quarkus), validate the generated CI/CD + k8s files,
# and compile (catches Velocity breakage and signature mismatches in either branch).
set -e

ARCHETYPE_DIR="$(cd "$(dirname "$0")" && pwd)"
TEST_DIR="${ARCHETYPE_DIR}/archetypeClaudeCodeTests"
STAMP="$(date +%s)"

echo "=== Step 1: Install archetype ==="
cd "$ARCHETYPE_DIR"
mvn clean install -DskipTests -q

# ---------------------------------------------------------------------------
# validate_pipelines / validate_k8s — run from inside a generated project dir.
# The pipeline templates are Velocity-filtered, so CI variable syntax ($VAR,
# ${{ }}, $(...)) has to survive as ${symbol_dollar} escapes. A mangled escape or a
# "##" YAML comment eaten by Velocity produces a file that still looks plausible but
# no longer parses — check that here rather than discovering it in someone's CI.
# ---------------------------------------------------------------------------
validate_pipelines() {
python3 - <<'PYEOF'
import sys, yaml, re

yaml_files = [".github/workflows/build.yml", ".gitlab-ci.yml", "azure-pipelines.yml"]
all_files = yaml_files + ["Jenkinsfile"]
failures = []

for f in yaml_files:
    try:
        yaml.safe_load(open(f).read())
    except Exception as e:
        failures.append("%s does not parse as YAML: %s" % (f, e))

for f in all_files:
    text = open(f).read()
    leaks = [t for t in ("symbol_dollar", "#if(", "#end", "#set(", "#parse(", "#else")
             if t in text]
    if re.search(r"\$\{(artifactId|serviceName|package|framework|version)\}", text):
        leaks.append("unresolved-archetype-variable")
    if leaks:
        failures.append("%s leaked Velocity markup: %s" % (f, ", ".join(leaks)))

for f in failures:
    print("  FAIL: " + f)
sys.exit(1 if failures else 0)
PYEOF
}

# NOTE: `kubectl --dry-run=client` is NOT an offline validator — it contacts a cluster to
# fetch the OpenAPI schema and fails with "connection refused" without one. So the checks
# below are structural and run entirely offline. They cover the failures that actually
# occur in hand-assembled manifests (label/selector mismatch, a targetPort naming a port
# that does not exist, an unquoted integer in ConfigMap data) — none of which schema
# validation would catch either. If a cluster IS reachable, a server-side dry run is
# added on top.
validate_k8s() {
python3 - <<'PYEOF'
import sys, yaml

docs = {}
for name in ("deployment", "service", "configmap", "secret"):
    with open("k8s/%s.yaml" % name) as fh:
        docs[name] = yaml.safe_load(fh)

failures = []

for name, doc in docs.items():
    for key in ("apiVersion", "kind"):
        if not doc.get(key):
            failures.append("%s.yaml is missing %s" % (name, key))
    if not doc.get("metadata", {}).get("name"):
        failures.append("%s.yaml is missing metadata.name" % name)

dep, svc = docs["deployment"], docs["service"]
pod_labels = dep["spec"]["template"]["metadata"]["labels"]

# A selector that does not match the pod template means zero endpoints, silently.
if dep["spec"]["selector"]["matchLabels"] != pod_labels:
    failures.append("deployment selector.matchLabels != template.metadata.labels")
for k, v in svc["spec"]["selector"].items():
    if pod_labels.get(k) != v:
        failures.append("service selector %s=%s does not match the pod labels" % (k, v))

container = dep["spec"]["template"]["spec"]["containers"][0]
port_names = {p["name"] for p in container.get("ports", [])}

for port in svc["spec"]["ports"]:
    target = port.get("targetPort")
    if isinstance(target, str) and target not in port_names:
        failures.append("service targetPort %r has no matching container port name" % target)

for probe in ("startupProbe", "livenessProbe", "readinessProbe"):
    spec = container.get(probe)
    if not spec:
        failures.append("container has no %s" % probe)
        continue
    port = spec["httpGet"].get("port")
    if isinstance(port, str) and port not in port_names:
        failures.append("%s port %r has no matching container port name" % (probe, port))

refs = container.get("envFrom", [])
declared = {docs["configmap"]["metadata"]["name"], docs["secret"]["metadata"]["name"]}
for ref in refs:
    for kind in ("configMapRef", "secretRef"):
        if kind in ref and ref[kind]["name"] not in declared:
            failures.append("envFrom %s references %r, which no generated file declares"
                            % (kind, ref[kind]["name"]))
if len(refs) != 2:
    failures.append("expected envFrom to reference both the ConfigMap and the Secret")

# Kubernetes rejects non-string values in ConfigMap/Secret data — an unquoted port is an int.
for name in ("configmap", "secret"):
    field = "data" if name == "configmap" else "stringData"
    for key, value in (docs[name].get(field) or {}).items():
        if not isinstance(value, str):
            failures.append("%s.yaml key %s is %s, must be a quoted string"
                            % (name, key, type(value).__name__))

# Credentials belong in the Secret, and the Secret ships empty.
SECRETISH = ("PASSWORD", "SECRET", "API_KEY", "ACCESS_KEY", "TOKEN")
for key, value in (docs["configmap"].get("data") or {}).items():
    if any(word in key.upper() for word in SECRETISH) and value.strip():
        failures.append("configmap.yaml key %s looks like a credential and has a value" % key)
for key, value in (docs["secret"].get("stringData") or {}).items():
    if value != "":
        failures.append("secret.yaml key %s ships a non-empty value" % key)

for f in failures:
    print("  FAIL: " + f)
sys.exit(1 if failures else 0)
PYEOF
}

# ---------------------------------------------------------------------------
# validate_framework <SPRINGBOOT|QUARKUS> — generate a maximal project for that
# framework, then run the pipeline + k8s checks and compile it. The interface /
# backend / operation lists are identical for both; only -Dframework differs.
# ---------------------------------------------------------------------------
validate_framework() {
  local framework="$1"
  local fw_lc
  fw_lc="$(echo "$framework" | tr '[:upper:]' '[:lower:]')"
  local project_name="camelbee-bbtest-validate-${fw_lc}-${STAMP}"

  echo ""
  echo "########################################################################"
  echo "### ${framework}"
  echo "########################################################################"

  echo "=== Step 2 (${framework}): Generate test project ==="
  mkdir -p "$TEST_DIR"
  cd "$TEST_DIR"
  rm -rf "$project_name"

  mvn archetype:generate -B \
    -DarchetypeGroupId=io.camelbee \
    -DarchetypeArtifactId=camelbee-archetype \
    -DarchetypeVersion=4.2.0 \
    -DgroupId=com.example \
    -DartifactId="$project_name" \
    -Dversion=1.0-SNAPSHOT \
    -Dpackage=com.mycompany \
    -Dframework="$framework" \
    -DserviceName=myservice \
    -Dinterfaces=REST,SOAP,FILE,FTP,SFTP,JMS,SQL,JPA,AMQP,KAFKA,GRAPHQL,MCP,WEBSOCKET,GRPC,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3 \
    -DinterfacesDetails=OAUTH_K-AVRO-JSON-PROTO-XML,SOAP,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA,AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,POSTGRESQL-AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,OAUTH_K-GRAPHQL,OAUTH_K-MCP,XML,GRPC,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML,AVRO-JSON-PROTO-XML-CSVJ-CSVX-CSVP-CSVA \
    -DinterfacesOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO \
    -Dbackends=REST,SOAP,AMQP,SQL,JPA,JMS,FILE,FTP,SFTP,KAFKA,GRPC,MOCK,MQTT,RABBITMQ,AWSSQS,CASSANDRA,MONGODB,AWSDYNAMODB,AWSS3,AWSSNS,CACHE,LANGCHAIN4JAGENT,LANGCHAIN4JEMBEDDING \
    -DbackendsDetails=JSON,SOAP,XML,POSTGRESQL,POSTGRESQL,AVRO,JSON,JSON,JSON,PROTO,OAUTH,MOCK,JSON,JSON,JSON,JSON,JSON,JSON,JSON,JSON,REDIS,OPENAI-MCP,QDRANT \
    -DbackendsOperations=LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,LSO-CRO-CRB-GEO-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO-CRB-REO-UPO-DEO,CRO,LSO-CRO-CRB-GEO-REO-UPO-DEO \
    -Dpipelines=all \
    -Ddeployment=kubernetes

  cd "$project_name"

  echo "=== Step 3 (${framework}): Validate generated CI/CD pipelines ==="
  if ! validate_pipelines; then
    echo "  ERROR: generated CI/CD pipeline files are malformed — see failures above."
    exit 1
  fi
  echo "  All four pipeline files parse cleanly."

  echo "=== Step 3b (${framework}): Validate generated Kubernetes manifests ==="
  if ! validate_k8s; then
    echo "  ERROR: generated Kubernetes manifests are malformed — see failures above."
    exit 1
  fi
  echo "  k8s manifests pass structural validation."

  if command -v kubectl >/dev/null 2>&1 && kubectl cluster-info >/dev/null 2>&1; then
    if ! kubectl apply --dry-run=server -f k8s/ >/dev/null 2>&1; then
      echo "  ERROR: k8s manifests failed kubectl --dry-run=server."
      kubectl apply --dry-run=server -f k8s/ || true
      exit 1
    fi
    echo "  k8s manifests pass kubectl --dry-run=server."
  else
    echo "  No reachable cluster — skipping the server-side dry run (structural checks still ran)."
  fi

  echo "=== Step 4 (${framework}): Compile (catches all signature mismatches) ==="
  mvn compile test-compile -q 2>&1

  echo "=== ${framework}: OK — generates, validates and compiles ==="
  echo "Project: $TEST_DIR/$project_name"
}

validate_framework SPRINGBOOT
validate_framework QUARKUS

echo ""
echo "=== SUCCESS: SpringBoot + Quarkus both generate, validate and compile ==="
echo ""
echo "To run BB tests manually (either project):"
echo "  cd $TEST_DIR/camelbee-bbtest-validate-<framework>-${STAMP}"
echo "  mvn package -DskipTests"
echo "  mvn verify -Pblack-box-test"
