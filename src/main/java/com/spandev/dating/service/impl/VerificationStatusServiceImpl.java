package com.spandev.dating.service.impl;

import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.VerificationStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationStatusServiceImpl implements VerificationStatusService {

    private final UserPhotoRepository photoRepository;

    @Override
    public VerificationStatusDto getVerificationStatus(User currentUser) {

        VerificationStatusDto statusDto = new VerificationStatusDto()
                .setVerified(currentUser.getVerified())
                .setVerificationPhotoStatus(verificationStatus(currentUser));

        List<UserPhoto> photoList = photoRepository.getUserPhotos(currentUser.getId());
        if (!photoList.isEmpty()) {

            int verifiedCnt = Math.toIntExact(photoList.stream()
                    .filter(
                            e -> e.getVerified() && e.getFinalStatus().equals(FinalModerationStatus.APPROVED)
                    ).count());
            int pendingCnt = Math.toIntExact(photoList.stream()
                    .filter(
                            e -> e.getFinalStatus().equals(FinalModerationStatus.PENDING)
                    ).count());
            int rejectedCnt = Math.toIntExact(photoList.stream()
                    .filter(
                            e -> e.getFinalStatus().equals(FinalModerationStatus.REJECTED)
                    ).count());

            statusDto
                    .setTotalPhotosCnt(photoList.size())
                    .setVerifiedPhotosCnt(verifiedCnt)
                    .setPendingPhotosCnt(pendingCnt)
                    .setBlockedPhotosCnt(rejectedCnt);
        }

        return statusDto;
    }

    private String verificationStatus(User currentUser) {

        String status;
        if (currentUser.getPhotoVerificationStatus() != null) {

            status = currentUser.getPhotoVerificationStatus() == 2 ?
                    "pending" :
                    currentUser.getPhotoVerificationStatus() == 1 ?
                            "approved" :
                            "rejected";
        } else {

            status = "no";
        }

        return status;
    }
}
