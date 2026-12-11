package com.alexandranstr.inside.server.repository

import com.alexandranstr.inside.server.database.ConflictRulesTable
import com.alexandranstr.inside.server.database.DatabaseFactory.dbQuery
import com.alexandranstr.inside.server.models.ConflictRule
import org.jetbrains.exposed.v1.jdbc.selectAll

class ConflictRuleRepository {

    suspend fun getAll(): List<ConflictRule> = dbQuery {
        ConflictRulesTable.selectAll().map {
            ConflictRule(
                categoryA = it[ConflictRulesTable.categoryA],
                categoryB = it[ConflictRulesTable.categoryB],
                severity = it[ConflictRulesTable.severity],
                message = it[ConflictRulesTable.message],
            )
        }
    }
}
