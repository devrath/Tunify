package com.istudio.tunify.core.preferences.api

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.appDataStore by preferencesDataStore(name = "tunify_preferences")