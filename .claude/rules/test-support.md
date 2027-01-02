---
paths:
  - "src/test/java/**/testsupport/**"
  - "src/test/java/**/util/builders/**"
  - "src/test/java/**/*Builder.java"
  - "src/test/java/**/*Fixture.java"
  - "src/test/java/**/*Fixtures.java"
---

# Test support classes

A builder constructs an object that the test adjusts. A fixture hands out ready material that tests use as is. `api/testsupport` holds what tests across packages share: fixtures, doubles, shared assertions and schema readers.

New support classes follow these rules whole, and a change to an existing one follows them in the members it adds or changes. Restyle the rest of a class only when the task asks for it, so a diff stays about its change.

## Reuse before writing

- Bean Validation tests take their validator from `ValidatorFixture`, held in an `@AutoClose` static field, and check violations with `ConstraintViolationAssertions`.
- Message-queue client tests use `RecordingProxyClient`.
- Tests of the published OpenAPI document read schemas through `OpenApiSchemaTestSupport` and check wording with `OpenApiProseAssertions`.
- A helper that a second test class needs moves to `api/testsupport`, or next to the tests when one package uses it. A shared class that lacks a case is extended.

## Builders

```java
/** Builds a minimal valid data attribute; tests override only the field their scenario is about. */
public final class DataAttributeV3Builder {

    private String name = "test-attribute";

    public static DataAttributeV3Builder aDataAttribute() {
        return new DataAttributeV3Builder();
    }

    public DataAttributeV3Builder withName(String name) {
        this.name = name;
        return this;
    }

    public DataAttributeV3 build() { ... }
}
```

- Each type has one `public final class XxxBuilder` in `util/builders`, entered through a static article-and-noun method such as `aDataAttribute()`.
- Defaults are field initializers, so `build()` with no overrides yields a minimal valid object.
- Each overridable field has one `withXxx(value)` returning `this`. `build()` wraps checked exceptions as unchecked ones such as `UncheckedIOException`.
- The class Javadoc states what the defaults produce.

## Fixtures

- A fixture class is named `XxxFixtures` and is `public final` with a private constructor and a class Javadoc, and its static factories are named after what they return: `CryptographyDtoFixtures.validPublicKeyData()`, `ExplicitCurveFixtures.explicit(curveName)`.
- A fixture that owns a resource is an `AutoCloseable` instance named `XxxFixture`, such as `ValidatorFixture`.
- A value that tests depend on is a named constant such as `EXPORT_PASSPHRASE`.

## Shared assertions

- A class of shared assertions is named `XxxAssertions`, and each failure message shows the actual state, such as the violations that did fire.

## Verification

Run the affected tests after changing a support class, since a builder or fixture that drops or changes a field still compiles.
