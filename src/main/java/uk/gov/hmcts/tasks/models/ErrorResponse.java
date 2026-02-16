package uk.gov.hmcts.tasks.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ErrorResponse {

    private String error;
    private String message;
}
