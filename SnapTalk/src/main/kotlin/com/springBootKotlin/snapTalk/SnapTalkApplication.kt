package com.springBootKotlin.snapTalk

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SnapTalkApplication


fun main(args: Array<String>) {
	runApplication<SnapTalkApplication>(*args)
}
