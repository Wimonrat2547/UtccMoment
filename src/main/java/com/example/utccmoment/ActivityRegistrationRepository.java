package com.example.utccmoment;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ActivityRegistrationRepository extends MongoRepository<ActivityRegistration, String> {
    // เอาไว้โชว์กิจกรรมของนักศึกษา
    List<ActivityRegistration> findByStudentId(String studentId);
}