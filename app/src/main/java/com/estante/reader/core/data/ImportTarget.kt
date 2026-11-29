package com.estante.reader.core.data

/** Destino de uma importação. Decisão pura, sem Android nem Room, para ser testada em JVM. */
sealed interface ImportTarget {
    val id: String

    /** Registro antigo sem hash (importação legada): é reaproveitado e atualizado. */
    data class UpdateLegacy(val prior: ComicEntity) : ImportTarget {
        override val id: String get() = prior.id
    }

    /**
     * Item novo, identificado pelo hash do conteúdo. Um registro anterior com a mesma URI
     * não é alterado, então seus grifos continuam no item antigo.
     */
    data class CreateNew(override val id: String) : ImportTarget
}

/**
 * Escolhe o destino da importação. O chamador já trata conteúdo idêntico
 * (findByContentHash) antes de chegar aqui; por isso [contentHash] não pode ser igual ao do registro anterior.
 */
fun resolveImportTarget(prior: ComicEntity?, contentHash: String): ImportTarget {
    require(prior?.contentHash != contentHash) { "Conteúdo já importado: trate antes de escolher um destino." }
    return if (prior != null && prior.contentHash == null) {
        ImportTarget.UpdateLegacy(prior)
    } else {
        ImportTarget.CreateNew(contentHash)
    }
}
