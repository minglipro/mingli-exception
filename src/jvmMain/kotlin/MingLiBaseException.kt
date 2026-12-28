package com.mingliqiye.exception

actual open class MingLiBaseException
    @JvmOverloads
    actual constructor(
        message: String?,
        cause: Throwable?,
        enableSuppression: Boolean,
        writableStackTrace: Boolean,
    ) : RuntimeException(message, cause, enableSuppression, writableStackTrace)
