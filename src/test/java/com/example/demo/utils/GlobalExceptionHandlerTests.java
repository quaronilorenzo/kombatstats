package com.example.demo.utils;

import com.example.demo.post.costants.PostErrors;
import com.example.demo.post.entity.Post;
import com.example.demo.user.costants.UserErrors;
import com.example.demo.user.exceptions.DuplicatedUserException;
import com.example.demo.user.exceptions.InvalidCredentialsException;
import com.example.demo.user.exceptions.UnauthenticatedUserException;
import com.example.demo.user.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.util.TypeInformation;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();
    private final WebRequest webRequest = mock(WebRequest.class);

    @Test
    void handleDataIntegrityViolation_withInvalidEmailFormat_shouldReturnBadRequest() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(UserErrors.constraintEmailFormat);

        ResponseEntity<Object> response = globalExceptionHandler.handleDataIntegrityViolation(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals(UserErrors.emailFormatMessage, problem.getTitle()),
                () -> assertEquals("email must be a valid email address", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.emailFormatUri), problem.getType())
        );
    }

    @Test
    void handleDataIntegrityViolation_withDuplicateEmail_shouldReturnConflict() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(UserErrors.constraintEmailUnique);

        ResponseEntity<Object> response = globalExceptionHandler.handleDataIntegrityViolation(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.CONFLICT, response.getStatusCode()),
                () -> assertEquals(UserErrors.userDuplicatedMessage, problem.getTitle()),
                () -> assertEquals("email is already used", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.userDuplicatedUri), problem.getType())
        );
    }

    @Test
    void handleDataIntegrityViolation_withBirthDateNotInPast_shouldReturnBadRequest() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(UserErrors.constraintBirthDatePast);

        ResponseEntity<Object> response = globalExceptionHandler.handleDataIntegrityViolation(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals(UserErrors.birthDatePastMessage, problem.getTitle()),
                () -> assertEquals("birthDate must be a date in the past", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.birthDatePastUri), problem.getType())
        );
    }

    @Test
    void handleDataIntegrityViolation_withUnknownConstraint_shouldReturnGenericConflict() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException("some_other_constraint");

        ResponseEntity<Object> response = globalExceptionHandler.handleDataIntegrityViolation(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.CONFLICT, response.getStatusCode()),
                () -> assertEquals("Data integrity violation", problem.getTitle()),
                () -> assertEquals("Database constraint violated", problem.getDetail()),
                () -> assertEquals(URI.create("http://localhost:8080/data-integrity-violation"), problem.getType())
        );
    }

    @Test
    void handleUserDuplicatedException_shouldReturnConflictWithEmailInDetail() {
        DuplicatedUserException ex = new DuplicatedUserException("john@example.com");

        ResponseEntity<Object> response = globalExceptionHandler.handleUserDuplicatedException(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.CONFLICT, response.getStatusCode()),
                () -> assertEquals(UserErrors.userDuplicatedMessage, problem.getTitle()),
                () -> assertEquals("john@example.com is already used", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.userDuplicatedUri), problem.getType())
        );
    }

    @Test
    void handleUserNotFound_shouldReturnNotFoundWithLookupValueInDetail() {
        UserNotFoundException ex = UserNotFoundException.byId(42L);

        ResponseEntity<Object> response = globalExceptionHandler.handleUserNotFound(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()),
                () -> assertEquals(UserErrors.userNotFoundMessage, problem.getTitle()),
                () -> assertEquals("user with id 42 not found", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.userNotFoundUri), problem.getType())
        );
    }

    @Test
    void handleMethodArgumentNotValid_withMissingField_shouldReturnMandatoryFieldError() {
        FieldError fieldError = new FieldError("user", "email", null, false, new String[]{"NotNull"}, null, null);
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getFieldError()).thenReturn(fieldError);

        ResponseEntity<Object> response = globalExceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals("email is mandatory", problem.getTitle()),
                () -> assertEquals("email must not be null", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.fieldMandatoryUri), problem.getType())
        );
    }

    @Test
    void handleMethodArgumentNotValid_withInvalidEmailField_shouldReturnEmailFormatError() {
        FieldError fieldError = new FieldError("user", "email", null, false, new String[]{"Email"}, null, null);
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getFieldError()).thenReturn(fieldError);

        ResponseEntity<Object> response = globalExceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals(UserErrors.emailFormatMessage, problem.getTitle()),
                () -> assertEquals("email must be a valid email address", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.emailFormatUri), problem.getType())
        );
    }

    @Test
    void handleMethodArgumentNotValid_withBirthDateNotInPast_shouldReturnPastDateError() {
        FieldError fieldError = new FieldError("user", "birthDate", null, false, new String[]{"Past"}, null, null);
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getFieldError()).thenReturn(fieldError);

        ResponseEntity<Object> response = globalExceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals(UserErrors.birthDatePastMessage, problem.getTitle()),
                () -> assertEquals("birthDate must be a date in the past", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.birthDatePastUri), problem.getType())
        );
    }

    @Test
    void handleMethodArgumentNotValid_withUnrecognizedValidationCode_shouldReturnGenericFieldError() {
        FieldError fieldError = new FieldError("user", "username", null, false, new String[]{"Size"}, null, null);
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getFieldError()).thenReturn(fieldError);

        ResponseEntity<Object> response = globalExceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals("username is invalid", problem.getTitle()),
                () -> assertEquals("username failed validation", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.fieldInvalidUri), problem.getType())
        );
    }

    @Test
    void handleMethodArgumentNotValid_withNoFieldError_shouldReturnUnknownFieldError() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getFieldError()).thenReturn(null);

        ResponseEntity<Object> response = globalExceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals("unknown is invalid", problem.getTitle()),
                () -> assertEquals("unknown failed validation", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.fieldInvalidUri), problem.getType())
        );
    }

    @Test
    void handleInvalidCredentials_shouldReturnUnauthorized() {
        ResponseEntity<Object> response = globalExceptionHandler.handleInvalidCredentials(
                new InvalidCredentialsException(), webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode()),
                () -> assertEquals(UserErrors.invalidCredentialsMessage, problem.getTitle()),
                () -> assertEquals("email or password is wrong", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.invalidCredentialsUri), problem.getType())
        );
    }

    @Test
    void handleUnauthenticatedUser_shouldReturnUnauthorized() {
        ResponseEntity<Object> response = globalExceptionHandler.handleUnauthenticatedUser(
                new UnauthenticatedUserException(), webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode()),
                () -> assertEquals(UserErrors.unauthenticatedMessage, problem.getTitle()),
                () -> assertEquals("a valid token is required to access this resource", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.unauthenticatedUri), problem.getType())
        );
    }

    @Test
    void handleAuthentication_shouldReturnUnauthorizedProblemDetail() {
        ResponseEntity<Object> response = globalExceptionHandler.handleAuthentication(
                new InsufficientAuthenticationException("Full authentication is required"), webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode()),
                () -> assertEquals(UserErrors.unauthenticatedMessage, problem.getTitle()),
                () -> assertEquals("a valid token is required to access this resource", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.unauthenticatedUri), problem.getType())
        );
    }

    @Test
    void handleAccessDenied_shouldReturnForbiddenWithoutLeakingTheExceptionMessage() {
        ResponseEntity<Object> response = globalExceptionHandler.handleAccessDenied(
                new AccessDeniedException("Access Denied"), webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode()),
                () -> assertEquals(UserErrors.accessDeniedMessage, problem.getTitle()),
                () -> assertEquals("you do not have permission to access this resource", problem.getDetail()),
                () -> assertEquals(URI.create(UserErrors.accessDeniedUri), problem.getType())
        );
    }

    @Test
    void handlePropertyReference_withUnknownSortProperty_shouldReturnBadRequest() {
        PropertyReferenceException ex = new PropertyReferenceException(
                "doesNotExist", TypeInformation.of(Post.class), List.of());

        ResponseEntity<Object> response = globalExceptionHandler.handlePropertyReference(ex, webRequest);
        ProblemDetail problem = (ProblemDetail) response.getBody();

        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode()),
                () -> assertEquals(PostErrors.sortPropertyInvalidMessage, problem.getTitle()),
                () -> assertEquals("unknown property: doesNotExist", problem.getDetail()),
                () -> assertEquals(URI.create(PostErrors.sortPropertyInvalidUri), problem.getType())
        );
    }
}
