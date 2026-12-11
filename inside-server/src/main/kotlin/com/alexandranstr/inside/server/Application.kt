package com.alexandranstr.inside.server

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import com.alexandranstr.inside.server.plugins.configureRouting
import com.alexandranstr.inside.server.plugins.configureSerialization
import com.alexandranstr.inside.server.plugins.configureStatusPages

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(CallLogging)
    configureSerialization()
    configureStatusPages()
    configureRouting()
}
