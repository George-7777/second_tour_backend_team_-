package ru.nto.team

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity @Table(name = "pass_request")
class PassRequest(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long = 0,
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn("host_id") var host: Staff = Staff(),
    var fullName: String = "",
    var phone: String = "",
    var organization: String? = null,
    var purpose: String = "",
    var validFrom: LocalDateTime = LocalDateTime.MIN,
    var validTo: LocalDateTime = LocalDateTime.MIN,
    @Enumerated(EnumType.STRING) var status: RequestStatus = RequestStatus.PENDING,
    var comment: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.MIN,
    var updatedAt: LocalDateTime = LocalDateTime.MIN,
)
