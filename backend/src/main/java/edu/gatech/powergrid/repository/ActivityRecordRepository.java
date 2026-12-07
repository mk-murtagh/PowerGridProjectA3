package edu.gatech.powergrid.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import edu.gatech.powergrid.model.ActivityRecord;

public interface ActivityRecordRepository extends CrudRepository<ActivityRecord, Long> {
    List<ActivityRecord> findByCompanyIdOrderByRecordIdDesc(int companyId);
}