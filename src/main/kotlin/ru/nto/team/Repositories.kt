package ru.nto.team

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

// TODO: extend JpaRepository only after the corresponding JPA model is connected.
// These interfaces are intentionally not active Spring Data repositories yet.
interface StaffRepository : JpaRepository<Staff, Long> {
    fun findByCode(code: String): Staff?
}
interface PassRequestRepository : JpaRepository<PassRequest, Long> {
    fun findByHostIdOrderByValidFrom(hostId: Long): List<PassRequest>
    fun findByHostIdAndStatusOrderByValidFrom(hostId: Long, status: RequestStatus): List<PassRequest>

    @Query("""
        SELECT COUNT(r) > 0 FROM PassRequest r
        WHERE r.host.id = :host_id
        AND r.status IN :statuses
        AND r.phone = :phone
        AND :validFrom < r.validTo
        AND r.validFrom < :validTo
    """)
    fun findConflictRequests(
        @Param("host_id") author: Long,
        @Param("statuses") statuses: Collection<RequestStatus>,
        @Param("phone") phone: String,
        @Param("validFrom") validFrom: LocalDateTime,
        @Param("validTo") validTo: LocalDateTime
    ): Boolean
}
