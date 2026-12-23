package io.github.outlinesplitter

/**
 * Startet die Verarbeitung in einem eigenen Thread. Das Fenster bleibt bedienbar und darf minimiert werden;
 * solange der Lauf dauert, geht der Rechner nicht in den Ruhezustand.
 */
object SplitRunner {
    /** Wird bei jedem Fortschritt aufgerufen (Taskleiste, Fenstertitel) und am Ende einmal mit finishedAt. */
    @Volatile var onTick: (RunProgress) -> Unit = {}

    fun start() {
        if (!SplitController.tryMarkStarting()) return
        Thread({
            KeepAwake.during { SplitController.runAll { p -> runCatching { onTick(p) } } }
        }, "split").apply { isDaemon = false }.start()
    }
}
