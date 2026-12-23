package dev.sebesta.dastlauncher.core.model

enum class NotificationActionKind {
    AnswerCall,
    DeclineCall,
    HangUpCall,
    ThumbsUp,
    ThumbsDown,
    MarkAsRead,
    Other,
    MarkAsUnread,
    Archive,
    Delete,
    Mute,
    ;

    fun isCall(): Boolean = this == AnswerCall || this == DeclineCall || this == HangUpCall
}
