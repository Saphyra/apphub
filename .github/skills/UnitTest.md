---
name: unit-test-generation
description: Generate unit tests following our my testing conventions. Use whenever creating, extending, or refactoring unit tests.
---

# Unit Test Generation Guidelines

## General principles

- Follow existing testing patterns in the repository.
- Write readable, maintainable and deterministic tests.
- Each test should verify one logical behavior.
- Avoid testing implementation details.
- Do not introduce unnecessary dependencies.
- The tested object is always called underTest.

## What libs to use

- Use AssertJ for assertions. (E.g. assertThat (myObject).isEqualTo (expectedObject))
- Use BDDMockito for mocking. (E.g. given (myMock.someMethod ()).willReturn (someValue))

## Method naming

- The test method name should start as the name of the method being tested.
- If there are multiple scenarios, append the scenario description to the method name. (E.g. for a method that accepts a boolean parameter, call it methodName_true and methodName_false)

## Test structure

- Follow Given, When, Then
- Keep each section separated by empty lines only.
- If a value returned by a method can be asserted by using only one assertThat (), instead of creating a variable, assert it directly. (E.g. assertThat (myObject.someMethod ()).isEqualTo (expectedValue))

## Mocking conventions

- Mock external dependencies.
- Do not mock the class being tested.
- Verify interactions only when they are relevant to the behavior.
- Do not verify method calls on mocked methods that are set up in a given () to return something.
- Use @Mock for dependencies and @InjectMocks for the class being tested.
- Mock DTOs when they have more than 3 fields.
- Use @Mock for mocked DTOs
- Order of mocks: 
  - @Mock dependencies
  - @InjectMocks class being tested
  - @Mock DTOs

## Test data

- Store test data in constants (E.g. private static final String OBJECT_ID = "object-id";)
- For UUID type, use UUID.randomUUID() instead of a constant.
- For Date/Time types, use the current time as reference (E.g. CURRENT_TIME = LocalDateTime.now(); EXPIRED_AT = CURRENT_TIME.minusDays(1);)
