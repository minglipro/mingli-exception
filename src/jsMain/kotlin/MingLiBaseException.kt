

package com.mingliqiye.exception

@OptIn(ExperimentalJsExport::class)
@JsExport
actual open class MingLiBaseException actual constructor(
    message: String?,
    cause: Throwable?,
    enableSuppression: Boolean,
    writableStackTrace: Boolean,
) : RuntimeException(message, cause)
