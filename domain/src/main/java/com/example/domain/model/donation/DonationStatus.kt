package com.example.domain.model.donation

enum class DonationStatus(val displayName: String) {
    CONFIRMED("Подтверждена"),
    IN_PROGRESS("На проверке"),
    DECLINED("Отклонена"),
    WITHOUT("Без статуса")
}
