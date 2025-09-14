package com.istudio.tunify.core.common.scopes.qualifiers

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppVersionName

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppVersionCode

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OsVersionCode

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainActivityClass