package com.snowballons.tukiwatch.db

import app.cash.sqldelight.db.SqlDriver
import com.snowballons.tukiwatch.model.Favorite
import com.snowballons.tukiwatch.model.UrlKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Outcome of a backup import, matching db.ts `{ imported, skipped }`. */
data class ImportOutcome(val imported: Int, val skipped: Int)

/**
 * 1:1 port of `app/lib/db.ts` over the same `favorites` table
 * (`Favorites.sq` keeps every column name, order, type and the UNIQUE).
 *
 * @param dispatcher blocking-DB dispatcher. Defaults to [Dispatchers.Default]
 *   because `Dispatchers.IO` does not exist in common code; the Android app
 *   passes IO, tests pass a confined single-thread dispatcher.
 */
class FavoritesRepository(
    driver: SqlDriver,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val queries = TukiWatchDatabase(driver).favoritesQueries

    private val normalizeLock = Mutex()
    private var normalizedOnce = false

    suspend fun getFavorites(): List<Favorite> {
        ensureNormalized()
        return withContext(dispatcher) {
            queries.selectAll { id, streamerName, originalUrl ->
                Favorite(id, streamerName, originalUrl)
            }.executeAsList()
        }
    }

    suspend fun isFavorite(originalUrl: String): Boolean {
        ensureNormalized()
        val key = UrlKey.normalize(originalUrl)
        if (key.isEmpty()) return false
        return withContext(dispatcher) {
            queries.existsByUrl(key).executeAsOneOrNull() != null
        }
    }

    /** False when the URL is already favorited — db.ts's exact return contract. */
    suspend fun addFavorite(streamerName: String, originalUrl: String): Boolean {
        ensureNormalized()
        val key = UrlKey.normalize(originalUrl)
        if (key.isEmpty()) return false
        // One statement: INSERT OR IGNORE lets the UNIQUE index decide, so two
        // racing adds cannot both pass a pre-check and insert twice.
        return withContext(dispatcher) {
            queries.insert(streamerName, key).value > 0L
        }
    }

    suspend fun removeFavorite(id: Long) {
        withContext(dispatcher) { queries.deleteById(id) }
    }

    /** Id of a stored URL, for removal-by-URL callers (db.ts removed by id). */
    suspend fun idForUrl(originalUrl: String): Long? {
        ensureNormalized()
        val key = UrlKey.normalize(originalUrl)
        if (key.isEmpty()) return null
        return withContext(dispatcher) {
            queries.existsByUrl(key).executeAsOneOrNull()
        }
    }

    /**
     * Import in one transaction: existing URLs count as skipped, and a large
     * backup is one commit instead of two small statements per row.
     */
    suspend fun importAll(items: List<ExportedFavorite>): ImportOutcome {
        ensureNormalized()
        return withContext(dispatcher) {
            var imported = 0
            var skipped = 0
            queries.transaction {
                for (item in items) {
                    val key = UrlKey.normalize(item.originalUrl)
                    if (key.isEmpty() || queries.insert(item.streamerName, key).value == 0L) {
                        skipped++
                    } else {
                        imported++
                    }
                }
            }
            ImportOutcome(imported, skipped)
        }
    }

    /**
     * Rewrites rows saved before URL canonicalisation, and drops rows that only
     * differ in spelling. Runs once per repository instance, before any read or
     * write that compares URLs. Idempotent: a second pass changes nothing.
     */
    private suspend fun ensureNormalized() {
        if (normalizedOnce) return
        normalizeLock.withLock {
            if (normalizedOnce) return@withLock
            withContext(dispatcher) {
                queries.transaction {
                    val rows = queries.selectAll().executeAsList()
                    for (row in rows) {
                        val canonical = UrlKey.normalize(row.original_url)
                        if (canonical == row.original_url) continue
                        val duplicate = canonical.isNotEmpty() &&
                            queries.existsByUrl(canonical).executeAsOneOrNull() != null
                        if (canonical.isEmpty() || duplicate) {
                            // Oldest row (lowest id) wins; this one is a duplicate.
                            queries.deleteById(row.id)
                        } else {
                            queries.updateUrl(canonical, row.id)
                        }
                    }
                }
            }
            normalizedOnce = true
        }
    }
}
