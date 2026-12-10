package org.mediaportal.cms.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.util.List;

public class ApiException extends ErrorResponseException {

    private ApiException(HttpStatus status, ProblemDetail problem) {
        super(status, problem, null);
    }

    public static ApiException notFound(String detail) {
        return new ApiException(HttpStatus.NOT_FOUND, ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail));
    }

    public static ApiException invalidField(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, invalidInput(List.of(new FieldViolation(field, message))));
    }

    static ProblemDetail invalidInput(List<FieldViolation> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Проверьте входные данные");
        problem.setProperty("errors", errors);
        return problem;
    }
}
