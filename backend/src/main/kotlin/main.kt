package com.example

import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import java.sql.SQLException

fun main(args: Array<String>) {

    try{
        connectToDatabase().use{connection -> println("Подключение к PostgreSQL успешно!")
    }}
    catch (e: SQLException){
        println("Не удалось подключиться к PostgreSQL: \${e.message}")
    }

    embeddedServer(
        factory = io.ktor.server.netty.Netty,
        port = 8080,
        host = "0.0.0.0",
        module = Application::rootModule
    ).start(wait = true)
}
