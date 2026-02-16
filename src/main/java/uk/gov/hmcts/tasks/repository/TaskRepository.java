package uk.gov.hmcts.tasks.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import uk.gov.hmcts.tasks.models.Task;

@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
}