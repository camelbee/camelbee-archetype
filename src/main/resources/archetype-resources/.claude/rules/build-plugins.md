#parse("/__pipeline_flags.vm")
#parse("/__deployment_flags.vm")
#parse("/__interface_details_operations.vm")
#parse("/__interface_details_operations_helper.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
---
paths:
  - "pom.xml"
#if($showGithubPipeline)
  - ".github/workflows/*.yml"
#end
#if($showGitlabPipeline)
  - ".gitlab-ci.yml"
#end
#if($showJenkinsPipeline)
  - "Jenkinsfile"
#end
#if($showAzurePipeline)
  - "azure-pipelines.yml"
#end
#if($showKubernetes)
  - "k8s/*.yaml"
#end
## Contract/spec files: editing one of these is what makes a regeneration necessary, so this rule
## has to load automatically when the agent touches them - the generated model classes must never
## be hand-edited, and this file is where that is documented.
  - "src/main/resources/**/*.yaml"
  - "src/main/resources/**/*.xsd"
  - "src/main/resources/**/*.xjb"
  - "src/main/resources/**/*.proto"
  - "src/main/resources/**/*.avsc"
  - "src/main/resources/**/*.wsdl"
  - "src/main/resources/**/*.graphqls"
---
${symbol_pound} Build Plugins & Code Generation

This file documents all Maven plugins that generate, transform, or post-process code in this CamelBee microservice, and what to do after you edit a spec. **Do NOT modify plugin versions or configurations unless explicitly asked.**

> **You are reading this because you touched a spec file or the pom.** If you edited a spec
> (`.yaml`, `.xsd`, `.proto`, `.avsc`, `.wsdl`, `.graphqls`), the Java under
> `target/generated-sources/` is now **stale** — see § "Regenerating after a spec change" below
> before you compile or run tests.

---

${symbol_pound}${symbol_pound} Code Generation Pipeline

All code generation happens during `./mvnw generate-sources`. The pipeline:

```
Spec files (YAML/XSD/proto/avsc/WSDL)
    |
    v
Maven Plugins (generate-sources phase)
    |
    v
target/generated-sources/{format}/  (Java classes)
    |
    v
Post-processing (annotation injection, descriptor copy, cleanup)
    |
    v
Ready for compilation
```

---

${symbol_pound}${symbol_pound} Plugin Reference

${symbol_pound}${symbol_pound}${symbol_pound} 1. OpenAPI Generator (`org.openapitools:openapi-generator-maven-plugin`)

Generates Java model classes (POJOs) from OpenAPI YAML specs.

| Execution | Input | Output Package | When |
|-----------|-------|----------------|------|
| REST/MCP API models | `src/main/resources/openapi/order-api.yaml` | `${package}.model.api.json` | REST, MCP, WebSocket, or JSON formats |
| MCP API models | `src/main/resources/mcp/order-mcp-api.yaml` | `${package}.model.api.mcp` | MCP interface |
| REST backend models | `src/main/resources/backends/openapi/purchase-api.yaml` | `${package}.model.infra.json` | REST backend |

**Key config:**
#if( $framework.equals("SPRINGBOOT"))
- Generator: `spring` with `useSpringBoot3=true`
#elseif( $framework.equals("QUARKUS"))
- Generator: `jaxrs-spec` with `useJakartaEe=true`
#end
- Models only: `generateApis=false`, `generateSupportingFiles=false`
- Adds Jakarta validation annotations (`useBeanValidation=true`)
- Output: `target/generated-sources/openapi/`

**When to touch:** Modify the YAML spec, then `./mvnw generate-sources`. Never edit the generated Java files.

---

#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML"))
${symbol_pound}${symbol_pound}${symbol_pound} 2. CXF XJC Plugin (`org.apache.cxf:cxf-xjc-plugin`)

Generates JAXB-annotated Java classes from XSD schemas.

| Execution | Input | Output Package |
|-----------|-------|----------------|
| API XML models | `src/main/resources/xml/order.xsd` + `bindings.xjb` | `${package}.model.api.xml` |
#if($backendsDetails.contains("XML"))
| Backend XML models | `src/main/resources/backends/xml/purchase.xsd` + `bindings.xjb` | `${package}.model.infra.xml` |
#end

**Key config:**
- Uses `cxf-xjc-dv` extension for Java 8 date/time default values
- Binding file (`bindings.xjb`) controls type mappings (e.g., `xs:dateTime` → `LocalDateTime`)
- Output: `target/generated-sources/xml/`

---

${symbol_pound}${symbol_pound}${symbol_pound} 3. Maven Replacer Plugin (`com.google.code.maven-replacer-plugin:replacer`)

Post-processes XJC-generated Java files to fix `@XmlRootElement` annotations.

**Why this exists:** The CXF XJC plugin generates `@XmlRootElement` on all classes, but for proper XML marshaling/unmarshaling, the annotation needs to be positioned correctly with the right `name` attribute. The Replacer plugin:
1. Removes the auto-generated `@XmlRootElement` from specific classes
2. Re-adds `@XmlRootElement(name="...")` with the correct element name on the `public class` declaration

**Classes processed:** Order, Orders, OrderEvent, OrderEventResponse, Purchase, Purchases, Error

**When adding new XML root classes:** Add a new replacer execution pair in `pom.xml`:
```xml
<!-- Remove auto-generated annotation -->
<execution>
    <id>cleanup-NewClass</id>
    <phase>generate-sources</phase>
    <goals><goal>replace</goal></goals>
    <configuration>
        <file>target/generated-sources/xml/.../NewClass.java</file>
        <replacements>
            <replacement>
                <token>@XmlRootElement.*\n</token>
                <value></value>
            </replacement>
        </replacements>
        <regex>true</regex>
    </configuration>
</execution>
<!-- Add correct annotation -->
<execution>
    <id>add-NewClass</id>
    <phase>generate-sources</phase>
    <goals><goal>replace</goal></goals>
    <configuration>
        <file>target/generated-sources/xml/.../NewClass.java</file>
        <replacements>
            <replacement>
                <token>public class NewClass</token>
                <value>@XmlRootElement(name = "newClass")\npublic class NewClass</value>
            </replacement>
        </replacements>
    </configuration>
</execution>
```

---

#end
#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP") || $backendsDetails.contains("PROTO") || $interfaces.contains("GRPC") || $backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} 4. Protobuf Maven Plugin (`org.xolstice.maven.plugins:protobuf-maven-plugin`)

Compiles `.proto` files into Java Protobuf classes (and gRPC stubs when applicable).

| Execution | Input | Output | Goal |
|-----------|-------|--------|------|
#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP"))
| API proto models | `src/main/resources/proto/` | `target/generated-sources/proto/api/` | `compile` |
#end
#if($backendsDetails.contains("PROTO"))
| Backend proto models | `src/main/resources/backends/proto/` | `target/generated-sources/proto/infra/` | `compile` |
#end
#if($interfaces.contains("GRPC"))
| gRPC interface models | `src/main/resources/grpc/` | `target/generated-sources/proto/grpc/model/` | `compile` |
| gRPC interface stubs | `src/main/resources/grpc/` | `target/generated-sources/proto/grpc/api/` | `compile-custom` (grpc plugin) |
#end
#if($backends.contains("GRPC"))
| gRPC backend models | `src/main/resources/backends/grpc/` | `target/generated-sources/proto/grpc/backend/model/` | `compile` |
| gRPC backend stubs | `src/main/resources/backends/grpc/` | `target/generated-sources/proto/grpc/backend/api/` | `compile-custom` |
| gRPC descriptor set | `src/main/resources/backends/grpc/` | `target/services.dsc` | `compile` (with `writeDescriptorSet=true`) |
#end

**Key config:**
- Uses `os-maven-plugin` extension to detect OS for platform-specific `protoc` binary
- gRPC plugin: `io.grpc:protoc-gen-grpc-java` (generates service stubs)
#if($backends.contains("GRPC"))
- Descriptor set (`services.dsc`): required for WireMock gRPC mocking — auto-copied to `src/integration-test/resources/docker/wiremock/grpc/`
- Dummy classes from descriptor generation are auto-cleaned by `maven-clean-plugin`
#end

---

#end
#if($interfacesDetails.contains("AVRO") || $interfacesDetails.contains("CSVA") || $backendsDetails.contains("AVRO"))
${symbol_pound}${symbol_pound}${symbol_pound} 5. Avro Maven Plugin (`org.apache.avro:avro-maven-plugin`)

Generates Java classes from Avro schema (`.avsc`) files.

| Execution | Input | Output |
|-----------|-------|--------|
| API Avro models | `src/main/resources/avro/` | `target/generated-sources/avro/` (package `${package}.model.api.avro`) |
| Backend Avro models | `src/main/resources/backends/avro/` | `target/generated-sources/avro/` (package `${package}.model.infra.avro`) |

**Key config:** Goal: `schema`. Both executions write to the same output directory.

---

#end
#if($interfaces.contains("SOAP") || $backends.contains("SOAP"))
${symbol_pound}${symbol_pound}${symbol_pound} 6. CXF Codegen Plugin (`org.apache.cxf:cxf-codegen-plugin`)

Generates Java classes from WSDL files for SOAP service integration.

| Execution | Input | Output Package |
|-----------|-------|----------------|
| SOAP API | `src/main/resources/wsdl/OrderService.wsdl` + `bindings.xml` | `${package}.model.api.soap` |
| SOAP Backend | `src/main/resources/backends/wsdl/PurchaseService.wsdl` + `bindings.xml` | `${package}.model.infra.soap` |

**Key config:**
- Uses `cxf-xjc-ts` extension for Java 8 date/time support (`LocalDate`, `LocalDateTime`)
- Binding file controls JAXB mappings and package names
- Output: `target/generated-sources/cxf/`

---

#end
#if($backends.contains("GRPC"))
${symbol_pound}${symbol_pound}${symbol_pound} 7. Post-Processing Plugins (gRPC Backend)

Two plugins handle gRPC descriptor set post-processing:

**Maven Resources Plugin** (`maven-resources-plugin`):
- Phase: `process-sources`
- Copies `target/services.dsc` → `src/integration-test/resources/docker/wiremock/grpc/`
- This descriptor file enables WireMock to mock gRPC backend services

**Maven Clean Plugin** (`maven-clean-plugin`):
- Phase: `process-sources`
- Deletes `target/generated-sources/proto/descriptor-dummy/`
- The Protobuf plugin generates dummy Java classes as a side effect of descriptor set creation — these are unwanted duplicates

---

#end
${symbol_pound}${symbol_pound} MapStruct (Annotation Processor, not a Plugin)

MapStruct is configured as a **compiler annotation processor**, not a build plugin. It processes `@Mapper` annotations during compilation.

- Config class: `config/SharedMapperConfig.java`
#if( $framework.equals("SPRINGBOOT"))
- Component model: `spring` (generates Spring `@Component` implementations)
#elseif( $framework.equals("QUARKUS"))
- Component model: `cdi` (generates CDI `@ApplicationScoped` implementations)
#end
- Generated mapper implementations appear in `target/generated-sources/annotations/`
- Null mapping strategy: `NullValuePropertyMappingStrategy.IGNORE` (partial updates work correctly)

---

${symbol_pound}${symbol_pound} Regenerating after a spec change

Editing a spec does **not** update the Java. The classes under `target/generated-sources/` stay
stale until you regenerate, and the symptom is confusing: the code compiles against the *old*
model, so a renamed field looks like it silently did nothing.

```bash
./mvnw generate-sources
```

${symbol_pound}${symbol_pound}${symbol_pound} Which specs trigger which generator

| Edit this | Regenerated by |
|---|---|
| `src/main/resources/openapi/*.yaml` | OpenAPI Generator (REST / MCP API models) |
#if($backends.contains("REST"))
| `src/main/resources/backends/openapi/*.yaml` | OpenAPI Generator (REST backend models) |
#end
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX"))
| `src/main/resources/xml/*.xsd` + `bindings.xjb` | CXF XJC, then Maven Replacer |
#end
#if($backendsDetails.contains("XML"))
| `src/main/resources/backends/xml/*.xsd` + `bindings.xjb` | CXF XJC, then Maven Replacer |
#end
#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP"))
| `src/main/resources/proto/*.proto` | Protobuf Maven Plugin |
#end
#if($backendsDetails.contains("PROTO"))
| `src/main/resources/backends/proto/*.proto` | Protobuf Maven Plugin |
#end
#if($interfacesDetails.contains("AVRO") || $interfacesDetails.contains("CSVA"))
| `src/main/resources/avro/*.avsc` | Avro Maven Plugin |
#end
#if($backendsDetails.contains("AVRO"))
| `src/main/resources/backends/avro/*.avsc` | Avro Maven Plugin |
#end
#if($interfaces.contains("SOAP") || $backends.contains("SOAP"))
| `src/main/resources/wsdl/*.wsdl` + `bindings.xml` | CXF Codegen |
#end
#if($interfaces.contains("GRPC"))
| `src/main/resources/grpc/*.proto` | Protobuf Maven Plugin + gRPC plugin |
#end
#if($backends.contains("GRPC"))
| `src/main/resources/backends/grpc/*.proto` | Protobuf Maven Plugin + gRPC plugin (also regenerates the `services.dsc` descriptor set copied to the WireMock gRPC stub dir) |
#end
#if($interfaces.contains("GRAPHQL"))
| `src/main/resources/graphql/*.graphqls` | Read at runtime by the GraphQL interface — no code generation, but the schema and the API models must stay in step |
#end

${symbol_pound}${symbol_pound}${symbol_pound} Gotchas that cost real time

| Symptom | Cause / fix |
|---|---|
#if($interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP") || $backendsDetails.contains("PROTO") || $interfaces.contains("GRPC") || $backends.contains("GRPC"))
| A new `.proto` field never appears in the generated Java | **The Protobuf plugin does not reliably detect spec changes.** Force it: `./mvnw clean generate-sources`. This one looks like your edit was wrong when it was not. |
#end
| The IDE reports "cannot resolve symbol" on classes that exist on disk | IntelliJ has not indexed the output. Right-click `target/generated-sources/{plugin}/` → *Mark Directory as → Generated Sources Root*, or just run `./mvnw compile`. |
| `BUILD FAILURE` during `generate-sources` | Almost always a spec syntax error — YAML indentation, malformed XSD, bad proto syntax. Read the plugin's message before touching the pom. |
| OpenAPI classes land in an unexpected package | `modelPackage` / `apiPackage` in that execution's config in `pom.xml`. |
| Code compiles but behaves like the old model | You edited the spec and never regenerated. |

**`generate-sources` vs `compile`:** `./mvnw compile` runs `generate-sources` first, so it also
regenerates. Use `generate-sources` alone when you want to inspect the generated files *before*
compiling — useful when chasing a generation problem rather than a code problem.

${symbol_pound}${symbol_pound}${symbol_pound} After regenerating

1. **Never edit files under `target/generated-sources/`** — the next run overwrites them. Edit the spec.
2. **Never commit `target/`** — it is gitignored for a reason.
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML"))
3. **New XML root class?** Add the Maven Replacer execution pair in `pom.xml` so `@XmlRootElement` lands correctly — see § "Maven Replacer Plugin" above. Without it, marshaling fails at runtime.
#end
#if($framework.equals("QUARKUS"))
4. **New model class and you build native?** Register it in `config/ReflectionConfig.java` with `@RegisterForReflection`, or the native image fails at runtime.
#end
5. **Re-run tests** — `./mvnw test` at minimum. A changed spec very often breaks existing mapper tests, and that is the fastest signal that the change did what you meant.

---

${symbol_pound}${symbol_pound} Adding a New Spec File

When adding a new data model:

1. **Create the spec file** in the appropriate directory (see table above)
2. **Add a plugin execution** in `pom.xml` if the existing executions don't cover the new source directory
3. **Run** `./mvnw generate-sources` to verify generation works
4. **Never edit** the generated Java files — always edit the spec
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML"))
5. **For XML models:** add Maven Replacer executions for correct `@XmlRootElement` placement
#end
#if($framework.equals("QUARKUS"))
6. **For Quarkus native:** register new model classes in `config/ReflectionConfig.java`
#end

${symbol_pound}${symbol_pound} Common Mistakes

- Editing generated Java files instead of the spec → changes will be overwritten on next `generate-sources`
- Adding new proto/avro/xsd files without adding a plugin execution → models won't be generated
- Changing plugin versions → may break generation; these versions are tested by CamelBee
#if($interfacesDetails.contains("XML") || $interfacesDetails.contains("CSVX") || $backendsDetails.contains("XML"))
- Forgetting Maven Replacer for new XML root classes → `@XmlRootElement` will be wrong, causing marshaling failures
#end
#if($backends.contains("GRPC"))
- Deleting `services.dsc` or the WireMock gRPC directory → gRPC backend mocking will fail in integration tests
#end
#if($showAnyPipeline)

${symbol_pound}${symbol_pound} CI/CD Pipelines

Generated pipeline files:#if($showGithubPipeline) `.github/workflows/build.yml`#end#if($showGitlabPipeline) `.gitlab-ci.yml`#end#if($showJenkinsPipeline) `Jenkinsfile`#end#if($showAzurePipeline) `azure-pipelines.yml`#end

All of them run the same five stages, and each stage is a thin wrapper around a Maven
command this pom already supports — nothing is defined only in CI:

| Stage | Command | Where it is configured |
|---|---|---|
| build | `./mvnw clean package -DskipTests` | this `pom.xml` (code generation plugins) |
| unit-test | `./mvnw test` | maven-surefire-plugin (camelbee parent) |
| quality | `./mvnw verify -Pquality -DskipTests` | `quality` profile (camelbee parent): Checkstyle, PMD + CPD, SpotBugs |
| integration-test | `./mvnw jacoco:prepare-agent failsafe:integration-test failsafe:verify` | maven-failsafe-plugin, `**/*IntegrationTest.java` |
| black-box-test | `./mvnw package -DskipTests` then `./mvnw verify -Pblack-box-test` | `black-box-test` profile, `**/*BlackBoxTest.java` |

${symbol_pound}${symbol_pound}${symbol_pound} Rules

- **Build logic belongs in the pom, not the pipeline.** Adding a step means adding a
  plugin execution or profile here and calling it from every pipeline, so the providers
  stay interchangeable. A stage that only exists in one CI file is a bug.
- **`chmod +x ./mvnw` first.** The executable bit does not survive project generation, so
  every job runs it before the first `./mvnw`.
- **Package before black-box.** The black-box image is built from `target/`, so
  `package -DskipTests` must precede `verify -Pblack-box-test` in the same job/workspace.
- **Docker is required** for the integration-test and black-box-test stages
  (TestContainers).#if($showGitlabPipeline) On GitLab those two jobs default to `when: manual` — shared
  `docker:dind` runners cannot host the compose-based TestContainers setup, because the
  compose file bind-mounts init scripts from the repo. Read the comment block at the top
  of `.gitlab-ci.yml` before enabling them.#end
- **SonarQube is opt-in.** Each pipeline runs `sonar:sonar` only when a `SONAR_TOKEN`
  secret/variable exists, and skips silently otherwise. The plugin itself is already in
  the `quality` profile.
#if($framework == "QUARKUS")
- **The native stage is opt-in, with three modes.** `skip` (default), `build-only`, and
  `build-and-black-box` — the last runs `verify -Pblack-box-test -Dbbtest.native=true`,
  which switches `TestContainerConfiguration` to `compose-blackbox-native.yml` and builds
  the app image from `Dockerfile.native`. Never split the native compile and the native
  black-box run into separate jobs: `Dockerfile.native` copies `target/*-runner`, so they
  must share a workspace.
#end
#end

#if($showKubernetes)

${symbol_pound}${symbol_pound} Kubernetes Manifests

`k8s/` holds plain YAML — `deployment.yaml`, `service.yaml`, `configmap.yaml`,
`secret.yaml`. No Helm, no Kustomize. Apply with `kubectl apply -f k8s/`.

These are generated from this project's actual configuration, which is what makes them
worth keeping rather than rewriting:

| Generated from | Result |
|---|---|
| `${symbol_dollar}{framework}` | #if($framework == "QUARKUS")SmallRye Health probes: `/health/started`, `/health/live`, `/health/ready`#{else}Actuator probes at `/health` — base-path is `/`, so NOT `/actuator/health`#end |
| selected interfaces | container + Service ports: 8080 always#if($interfaces.contains("GRPC")), 8199 gRPC#end#if($framework == "SPRINGBOOT" && $interfaces.contains("WEBSOCKET")), 8299 WebSocket#end#if($interfaces.contains("MCP")), 8399 MCP#end |
| selected interfaces + backends | the complete set of env vars in the ConfigMap and Secret |
| black-box memory tuning | `resources.limits.memory: 4Gi` + `MaxRAMPercentage=70` in `JAVA_OPTS` |

${symbol_pound}${symbol_pound}${symbol_pound} Rules

- **The ConfigMap mirrors `compose-blackbox.yml` in variable NAMES only, never values.**
  The compose file points at test doubles (WireMock, LocalStack) with dev credentials;
  the ConfigMap carries placeholders for real services. Add a backend → add its variables
  to both files, with different values.
- **No credentials in the ConfigMap, ever.** They belong in `secret.yaml`, which ships
  every key with an empty value as a checklist for a secret manager. Never commit a real
  value into it.
- **Do not "correct" the probe paths** to the other framework's convention — the
  generated ones match this project's actual health configuration.
- **A new interface with its own port** needs an entry in both `deployment.yaml`
  (`ports:`) and `service.yaml` (`ports:`), plus the port table above.
- **Ingress, HPA, NetworkPolicy, ServiceMonitor, PodDisruptionBudget are intentionally
  absent** — they depend on the cluster's ingress controller, metrics stack and
  conventions. Add them as separate files rather than folding them into these four.
- **Validate before applying:** `kubectl apply --dry-run=client -f k8s/` catches schema
  errors offline; `--dry-run=server` also runs admission checks.
#end
