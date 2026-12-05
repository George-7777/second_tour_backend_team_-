package ru.nto.team

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity @Table(name = "staff")
class Staff(
    @Id var id: Long = 0,
    @Column(unique = true) var code: String = "",
    var fullName: String = ""
)
