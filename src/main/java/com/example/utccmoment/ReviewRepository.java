package com.example.utccmoment;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List; // 🔥 เพิ่มบรรทัดนี้

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {
    List<Review> findByActivityName(String activityName); // 🔥 เพิ่มตรงนี้

}
