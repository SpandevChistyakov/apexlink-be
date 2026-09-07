package com.spandev.dating.ws.iface;

public interface StaffNotificationService {

    void sendNewPendingTextsCnt();

    void sendNewPendingDescriptionCnt();

    void sendNewPendingPhotosCnt();

    void sendNewPendingVideosCnt();

    void sendNewVerificationPhotoEvent();
}
