# Test style

New and changed test methods follow this style, even in a file whose other tests do not. A test method is changed when the diff changes what it tests: its arrangement, its call or its assertions. A method edited only to follow a change elsewhere, such as a renamed type, a dropped argument or a swapped fixture, keeps its form. The rest of a file is restyled only when the task asks for it, so a diff stays about its change.

Before handing a change over, check each added or changed test against this file.

## Shape of a test

```java
@Test
void rejectsCipherRequest_whenItHasNoItems() {
    // given
    List<CipherDataV2Dto> noItems = List.of();
    CipherDataRequestV2Dto request = validCipherRequest();
    request.setCipherData(noItems);

    // when
    Set<ConstraintViolation<CipherDataRequestV2Dto>> violations = VALIDATOR.validate(request);

    // then
    assertHasViolation(violations, "cipherData", "cipherData must contain at least one item");
}

@Test
void throwsServerException_whenConnectorFails() {
    // given
    HttpStatus connectorFailure = HttpStatus.INTERNAL_SERVER_ERROR;
    stubJsonResponse(CERTIFICATE_ISSUED_PATH, connectorFailure, "{}");

    // when
    Executable reportIssued = () -> client.certificateIssued(connector, validCertificateIssuedRequest());

    // then
    ConnectorServerException exception = assertThrows(ConnectorServerException.class, reportIssued);
    assertEquals(connectorFailure, exception.getHttpStatus());
}
```

- A test body has `// given`, `// when` and `// then` blocks separated by blank lines. With nothing to arrange, `// given — <the state that exists or is absent>` names what the test relies on.
- A contract test takes the declaration under test, such as a controller method or a DTO class, in `// given`, reads its annotation or generates its schema in `// when`, and asserts on that in `// then`.
- An exception test binds the call to an `Executable` named after it in `// when` and passes it to `assertThrows` in `// then`, which may go on to check the returned exception, interactions or state.
- Assertions are JUnit's, statically imported, and the most specific one that fits, such as `assertEquals`, `assertNull` or `assertInstanceOf`. An `assertTrue` or `assertFalse` over a search passes a message that shows what was searched.
- The result under test keeps its explicit type; arrange-side locals may use `var` where the right-hand side shows the type.
- The value that drives the scenario is bound to a local named for why it matters (`noItems`, `connectorFailure`), and `// then` asserts against that local where the outcome carries it. A long literal (JSON, base64, PEM) becomes a `private static final` constant.
- A test method declares `throws Exception` when its body makes checked calls and omits the clause otherwise.

## One behaviour per test

- A test checks one behaviour. A second `// when`, or a name joining two behaviours with "And", means a second test. Many assertions on one action, or a long arrangement, are still one behaviour.
- A sequence stays in one test only when a step depends on an earlier step's effect, such as a JSON round trip. An outcome that is a pure function of its inputs is arranged directly, in separate tests or one `@ParameterizedTest`.
- Splitting an existing test carries over every assertion that relied on an earlier step. Derive the preconditions from the production code and run the suite, since a wrong precondition still compiles.

## Names

- Test methods are named for the behaviour they check, starting with what the system does: `rejectsCipherRequest_whenItHasNoItems`, `omitsKeyMaterial_whenSerialized`, `publishesBothVariants`. The usual shape is `verb_outcome_whenCondition`, whose condition opens with whatever word reads best and drops out when the behaviour is unconditional or the enclosing `@Nested` class already says it.
- Tests sharing a method-under-test prefix such as `listKeys_rejects…` usually form a group: a `@Nested` class named after the method, where each name starts with the verb.
- Lifecycle methods are named for what they arrange or release: `startMockServer()`, `createClient()`, `stopMockServer()`.

## Layout of a class

- `@Nested` classes are one level deep, named in PascalCase after what they group (`ListKeys`), and used only when a class has more than one group. A small class groups by method under test; a large one groups by theme once one group per method would leave many tiny groups. Each nested class may have its own `@BeforeEach`.
- Tests come first, and each helper sits at the bottom of the class whose tests use it; one that several nested classes share goes in the outer class, after the last of them. A separator line filled to about 80 characters opens the helpers block and each nested class, labelled `Helpers` or with the nested class's name:

  ```java
  // ── Helpers ───────────────────────────────────────────────────────────────
  ```

- A helper that touches only its parameters or static state is `private static`. A helper that acts is named as a verb phrase (`stubJsonResponse(...)`), and one that returns test data is named for what it returns (`validCipherRequest()`). A multi-line check that several tests share becomes an `assertXxx(...)` helper named after the expected state.
- A `@MethodSource` factory sits with the helpers but is named for the cases it returns (`invalidCipherRequests()`), and a case whose bare value leaves its purpose unclear is wrapped as `named("missing items", request)`.

## Test data and doubles

- DTOs that several test classes need come from builders and `XxxFixtures` classes: start from a valid object and override only the field the scenario is about.
- A client over the message queue is tested against `RecordingProxyClient`, and an HTTP client against WireMock.
- Search `api/testsupport`, `util/builders` and the `XxxFixtures` classes before writing a new builder, fixture, double or shared assertion, and follow `.claude/rules/test-support.md` when writing one.
