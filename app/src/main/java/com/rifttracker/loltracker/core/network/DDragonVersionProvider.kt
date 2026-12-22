package com.rifttracker.loltracker.core.network

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.rifttracker.loltracker.data.remote.api.DDragonApiService
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException

class DDragonVersionProvider(
    private val api: DDragonApiService,
    context: Context,
) {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutex = Mutex()

    @Volatile
    private var cachedVersion: String? = null

    suspend fun getVersion(): String {
        cachedVersion?.let { return it }

        return mutex.withLock {
            cachedVersion
                ?: fetchLatest()
                ?: prefs.getString(KEY_LAST_VERSION, null)?.also { cachedVersion = it }
                ?: error("Não foi possível obter a versão do Data Dragon")
        }
    }

    private suspend fun fetchLatest(): String? = try {
        api.getVersions().firstOrNull()?.also { version ->
            cachedVersion = version
            prefs.edit().putString(KEY_LAST_VERSION, version).apply()
        }
    } catch (e: IOException) {
        Log.w(TAG, "Falha de rede ao buscar versão do Data Dragon", e)
        null
    } catch (e: HttpException) {
        Log.w(TAG, "Erro HTTP ao buscar versão do Data Dragon", e)
        null
    } catch (e: SerializationException) {
        Log.w(TAG, "Resposta inválida de versões do Data Dragon", e)
        null
    }

    companion object {
        private const val TAG = "DDragonVersion"
        private const val PREFS_NAME = "rift_tracker_prefs"
        private const val KEY_LAST_VERSION = "ddragon_last_version"
    }
}
