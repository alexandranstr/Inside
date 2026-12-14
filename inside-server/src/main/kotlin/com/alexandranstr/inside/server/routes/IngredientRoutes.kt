package com.alexandranstr.inside.server.routes

import com.alexandranstr.inside.server.models.Ingredient
import com.alexandranstr.inside.server.service.IngredientService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.ingredientRoutes(service: IngredientService) {
    route("/ingredients") {
        get {
            val search = call.request.queryParameters["search"]
            call.respond(service.getAll(search))
        }
        get("{id}") {
            call.respond(service.getById(call.idParameter()))
        }
        post {
            val ingredient = call.receive<Ingredient>()
            call.respond(HttpStatusCode.Created, service.add(ingredient))
        }
        put("{id}") {
            val ingredient = call.receive<Ingredient>()
            call.respond(service.update(call.idParameter(), ingredient))
        }
        delete("{id}") {
            service.delete(call.idParameter())
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun RoutingCall.idParameter(): Int =
    parameters["id"]?.toIntOrNull() ?: throw IllegalArgumentException("Ingredient id must be a number")
