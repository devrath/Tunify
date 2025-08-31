package com.istudio.tunify.core.common.error

class AppErrorException(val appError: AppError) :
    RuntimeException("${appError.code}: ${appError.userMessage}", appError.cause)
