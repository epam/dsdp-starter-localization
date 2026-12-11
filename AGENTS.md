# AGENTS.md — ddm-starter-localization

> Global code style, Javadoc rules, environment config policy, and Git conventions
> are defined in the Global CLAUDE.md. This file covers only what
> is specific to this library.

## Build & Test Commands

```shell
# Full build: compile + unit tests + checkstyle + coverage
mvn verify

# Build without tests
mvn package -DskipTests

# Unit tests only
mvn test

# Run a single test class
mvn test -Dtest=MessageResolverTest

# Run a single test method
mvn test -Dtest=MessageResolverTest#testMessageResolver

# Checkstyle only
mvn checkstyle:check
```

> There are **no integration tests** in this project (`src/it/java/` does not exist).
> The `mvn failsafe:integration-test` command from the template is not applicable here.

## Architecture

Single-module Maven library (Spring Boot 4.1.x starter, Java 21). Consumers add it as
a Maven dependency; auto-configuration activates via `META-INF/spring/
org.springframework.boot.autoconfigure.AutoConfiguration.imports` (Spring Boot 3+ style).

### Package structure

```
com.epam.digital.data.platform.starter.localization
├── LocalizationAutoConfiguration    # @Configuration entry point, triggers @ComponentScan
│                                    # Configures LocaleResolver, JsonMessageSource,
│                                    # and LocaleChangeInterceptor
└── message/
    ├── MessageResolver             # @Component service for resolving localized messages
    ├── MessageTitle                # Interface for message title enums
    └── JsonMessageSource            # AbstractMessageSource implementation for JSON files
```

### Key patterns

- **Message loading**: Messages are stored in JSON files (`lang/messages_{language}.json`).
  `JsonMessageSource` loads and caches them per locale using Jackson.
- **Locale resolution**: `LocaleResolver` determines the current locale from the HTTP session.
  `LocaleChangeInterceptor` allows changing locale via `?lang=uk` or `?lang=en` query parameters.
- **Message retrieval**: Consumers inject `MessageResolver` and call `getMessage()` with either
  a string message code or a `MessageTitle` enum that implements the interface.
- **No security**: This is a localization library — no JWT, no authentication filter.

## Configuration Properties

Consumers configure this starter via `application.yaml`:

```yaml
locale:
  language: uk                       # Default language code (default: uk)
  resource-basename: lang/messages  # Base name for JSON message files (default: lang/messages)
```

> **Never** add default values for environment-specific properties in production code.
> Use `${ENV_VAR}` without `:default` fallback. The exceptions are `locale.language` (`:uk`)
> and `locale.resource-basename` (`:lang/messages`), which are acceptable defaults for a
> library starter.

## Code Style

### Language & toolchain
- Java 21, Spring Boot 4.1.x
- Uses Lombok (`@RequiredArgsConstructor`, `@Getter`, `@Setter`, `@NonNull`)
- Use `var` for local variables where the type is obvious from context

### Dependency injection
- **Constructor injection only** — prefer Lombok `@RequiredArgsConstructor` for simplicity
- Never use `@Autowired` field injection
- Annotate beans with `@Component`; use `@Configuration` + `@Bean` for infrastructure

### Logging
- Use SLF4J directly: `private final Logger log = LoggerFactory.getLogger(getClass());`
- For static contexts (utility/helper classes): `private static final Logger LOG = LoggerFactory.getLogger(Foo.class);`
- Instance loggers use `log` (lowercase); static loggers use `LOG` (UPPER_SNAKE_CASE)

### Imports & naming
- **Never** use fully qualified class names inline — always add an import
- Classes: `PascalCase`
- Methods and variables: `camelCase`
- Constants: `UPPER_SNAKE_CASE`
- Packages: `lowercase`

### Formatting
- Max line length: 120 characters
- Indentation: 2 spaces (no tabs)
- Follow Google Java Style Guide

### Javadoc
- Add Javadoc (`/** */`) to all public classes and public/package-private methods
- Include `@param`, `@return`, `@throws` tags where applicable
- Use `{@link}`, `{@code}` for references and inline code
- Use `//` only for short clarifying comments inside method bodies — never to describe
  what a class or method does

### Copyright header
Every new file must carry the Apache 2.0 license header (update year to current):
```java
/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
```

## Testing Conventions

- **Location**: `src/test/java/` — mirrors main source package structure
- **Naming**: `*Test.java`
- **Framework**: JUnit 5 with Spring test context (`@SpringExtension`), AssertJ for assertions
- **Class annotation**: `@ExtendWith(SpringExtension.class)` for tests requiring Spring beans
- **Bean injection**: Use `@Autowired` for test beans; use `@Import(TargetClass.class)` to import
  the class under test
- **Mocks**: Mockito acceptable for external dependencies; prefer actual Spring beans for
  integration with auto-configuration
- **Assertions**: AssertJ (`assertThat(...)`) for fluent assertions
- **Method naming**: `testXxx` or `shouldXxx` style (e.g., `testMessageResolver`)
- **Lifecycle**: `@BeforeEach` for shared setup; typically no teardown needed

### Coverage exclusions (Sonar)
The following are excluded from coverage enforcement and do not need tests:
- `LocalizationAutoConfiguration.java` — configuration class

## Git Conventions

- Commit message format: `[TICKET-ID] Short description` (imperative, under 72 chars)
- Run `mvn verify` before committing
- Never create git worktrees
