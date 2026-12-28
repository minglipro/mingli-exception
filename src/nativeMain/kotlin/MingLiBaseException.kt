package com.mingliqiye.exception

actual open class MingLiBaseException actual constructor(
    message: String?,
    cause: Throwable?,
    enableSuppression: Boolean,
    writableStackTrace: Boolean,
) : RuntimeException(message, cause)
