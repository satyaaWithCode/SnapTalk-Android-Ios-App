//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration
//import org.springframework.data.mongodb.core.convert.MongoCustomConversions
//import org.springframework.core.convert.converter.Converter
//import java.time.LocalDateTime
//import java.time.ZoneId
//import java.util.Date
//
//@Configuration
//class MongoConfig : AbstractMongoClientConfiguration() {
//
//    override fun getDatabaseName(): String = "snapTalk"
//
//    @Bean
//    override fun customConversions(): MongoCustomConversions {
//        val converters = listOf<Converter<*, *>>(
//            Converter<LocalDateTime, Date> { source ->
//                Date.from(source.atZone(ZoneId.systemDefault()).toInstant())
//            },
//            Converter<Date, LocalDateTime> { source ->
//                source.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
//            }
//        )
//        return MongoCustomConversions(converters)
//    }
//}
