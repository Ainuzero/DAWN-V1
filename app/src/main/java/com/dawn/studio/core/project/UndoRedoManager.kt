package com.dawn.studio.core.project

/**
 * Generic bounded undo/redo history stack for immutable state snapshots.
 */
class UndoRedoManager<T>(
    initialState: T,
    private val maxHistory: Int = 50
) {
    init {
        require(maxHistory > 0) { "maxHistory must be > 0" }
    }

    private val undoStack = ArrayDeque<T>()
    private val redoStack = ArrayDeque<T>()

    var currentState: T = initialState
        private set

    val canUndo: Boolean
        get() = undoStack.isNotEmpty()

    val canRedo: Boolean
        get() = redoStack.isNotEmpty()

    fun push(newState: T) {
        if (newState == currentState) return
        undoStack.addLast(currentState)
        if (undoStack.size > maxHistory) {
            undoStack.removeFirst()
        }
        redoStack.clear()
        currentState = newState
    }

    fun undo(): T? {
        if (undoStack.isEmpty()) return null
        redoStack.addLast(currentState)
        currentState = undoStack.removeLast()
        return currentState
    }

    fun redo(): T? {
        if (redoStack.isEmpty()) return null
        undoStack.addLast(currentState)
        currentState = redoStack.removeLast()
        return currentState
    }

    fun reset(state: T) {
        undoStack.clear()
        redoStack.clear()
        currentState = state
    }
}
