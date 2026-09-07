package com.spandev.dating.repository;

import com.spandev.dating.entity.UserVerificationPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationPhotoRepository extends JpaRepository<UserVerificationPhoto, Long> {

}
