package com.rifttracker.loltracker.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rifttracker.loltracker.BuildConfig
import com.rifttracker.loltracker.core.network.DDragonVersionProvider
import com.rifttracker.loltracker.core.network.OkHttpClientProvider
import com.rifttracker.loltracker.core.network.RetrofitProvider
import com.rifttracker.loltracker.data.local.AppDatabase
import com.rifttracker.loltracker.data.remote.api.DDragonApiService
import com.rifttracker.loltracker.data.remote.api.RiotApiService
import com.rifttracker.loltracker.data.repository.RecentSearchRepositoryImpl
import com.rifttracker.loltracker.data.repository.SummonerRepositoryImpl
import com.rifttracker.loltracker.domain.repository.RecentSearchRepository
import com.rifttracker.loltracker.domain.repository.SummonerRepository

/**
 * Injeção de dependência manual: um "container" simples que guarda uma única
 * instância de cada dependência (OkHttpClient, Retrofit, repositórios...) e as
 * entrega para quem precisar.
 *
 * As instâncias de OkHttp/Retrofit, repositórios e banco são criadas aqui com
 * `by lazy` e reaproveitadas pelo app. A MainActivity expõe uma instância
 * única deste container para os fragments usarem ao construir seus ViewModels.
 *
 * Por que não Hilt? Em um projeto real você usaria Hilt/Dagger para isso.
 * Aqui a ideia é primeiro sentir na mão o problema que a injeção de
 * dependência resolve (quem cria o quê, e quem entrega pra quem) antes de
 * usar uma ferramenta que faz isso por anotação.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val summonerRepository: SummonerRepository by lazy {
        SummonerRepositoryImpl(riotApi, ddragonVersionProvider)
    }
    private val okHttpClientProvider: OkHttpClientProvider by lazy {
        OkHttpClientProvider()
    }

    private val retrofitProvider: RetrofitProvider by lazy {
        RetrofitProvider(
            okHttpClientProvider = okHttpClientProvider,
            riotApiKey = BuildConfig.RIOT_API_KEY
        )
    }

    val riotApi: RiotApiService by lazy { retrofitProvider.riotApi }
    val ddragonApi: DDragonApiService by lazy { retrofitProvider.ddragonApi }

    val ddragonVersionProvider: DDragonVersionProvider by lazy {
        DDragonVersionProvider(ddragonApi, appContext)
    }
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "rift-tracker.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    val recentSearchRepository: RecentSearchRepository by lazy {
        RecentSearchRepositoryImpl(database.recentSearchDao())
    }

    companion object {
        private const val DATABASE_VERSION_1 = 1
        private const val DATABASE_VERSION_2 = 2
        private const val DATABASE_VERSION_3 = 3

        private val MIGRATION_1_2 = object : Migration(DATABASE_VERSION_1, DATABASE_VERSION_2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recent_searches ADD COLUMN profileIconUrl TEXT")
                db.execSQL("ALTER TABLE recent_searches ADD COLUMN rankTier TEXT")
                db.execSQL("ALTER TABLE recent_searches ADD COLUMN rankDivision TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(DATABASE_VERSION_2, DATABASE_VERSION_3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recent_searches ADD COLUMN region TEXT NOT NULL DEFAULT 'BR'")
            }
        }
    }
}
