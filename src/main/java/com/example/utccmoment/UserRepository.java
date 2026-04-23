package com.example.utccmoment;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    // สร้าง Method พิเศษเพื่อหา User จาก studentId
    Optional<User> findByStudentId(String studentId);
}
