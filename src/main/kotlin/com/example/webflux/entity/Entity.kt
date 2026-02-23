package com.example.webflux.entity

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table


@Table(name = "MessageData")
data class MessageData(

    @Id
    @Column("ID")
    var id: String,

    @Column("PHONE")
    var phone: String? = null,

    @Column("SND_MSG")
    var message: String? = null,

    @Column("RSLT_VAL")
    var result: String? = null,

)
