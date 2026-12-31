package com.moltobene.app.data

import kotlinx.coroutines.CancellationException

/**
 * Führt ein Schreiben in die Datenbank aus. Scheitert es (z. B. Speicher voll), stürzt die App nicht ab: [onError] meldet
 * es, damit die Oberfläche einen Hinweis zeigen kann.
 */
suspend fun guardWrite(onError: () -> Unit, block: suspend () -> Unit) {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onError()
    }
}
