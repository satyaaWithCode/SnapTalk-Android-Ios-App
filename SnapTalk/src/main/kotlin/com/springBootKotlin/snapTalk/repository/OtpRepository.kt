package com.springBootKotlin.snapTalk.repository

import com.springBootKotlin.snapTalk.entity.OtpEntity
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface OtpRepository : MongoRepository<OtpEntity , String> {


}