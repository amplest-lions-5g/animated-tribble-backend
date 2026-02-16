package uk.gov.hmcts.tasks.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Task {

    private int id;
    private String title;
    private String description;
    private String status;
    private LocalDateTime createdDate;
}
