package com.bonafide.orders.di

import android.content.Context
import androidx.room.Room
import com.bonafide.orders.data.export.ReportExporterImpl
import com.bonafide.orders.data.local.BonafideDatabase
import com.bonafide.orders.data.local.dao.BowlDao
import com.bonafide.orders.data.local.dao.MenuDao
import com.bonafide.orders.data.local.dao.OrderDao
import com.bonafide.orders.data.remote.ApiAuthRepository
import com.bonafide.orders.data.remote.SessionStore
import com.bonafide.orders.data.remote.api.ApiService
import com.bonafide.orders.data.remote.StaffRepositoryImpl
import com.bonafide.orders.data.remote.SyncRepositoryImpl
import com.bonafide.orders.data.repository.BowlRepositoryImpl
import com.bonafide.orders.data.repository.MenuRepositoryImpl
import com.bonafide.orders.data.repository.OrderRepositoryImpl
import com.bonafide.orders.data.settings.SettingsRepositoryImpl
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.repository.BowlRepository
import com.bonafide.orders.domain.repository.MenuRepository
import com.bonafide.orders.domain.repository.OrderRepository
import com.bonafide.orders.domain.repository.ReportExporter
import com.bonafide.orders.domain.repository.SettingsRepository
import com.bonafide.orders.domain.repository.StaffRepository
import com.bonafide.orders.domain.repository.SyncRepository
import com.bonafide.orders.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): BonafideDatabase =
        Room.databaseBuilder(ctx, BonafideDatabase::class.java, "bonafide.db").build()

    @Provides fun provideMenuDao(db: BonafideDatabase): MenuDao = db.menuDao()
    @Provides fun provideOrderDao(db: BonafideDatabase): OrderDao = db.orderDao()
    @Provides fun provideBowlDao(db: BonafideDatabase): BowlDao = db.bowlDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton fun provideGson(): Gson = Gson()

    @Provides @Singleton
    fun provideOkHttp(session: SessionStore): OkHttpClient = OkHttpClient.Builder()
        // Generous timeouts: a free server needs up to a minute to wake up after being idle.
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val token = session.token
            val request = if (token != null) {
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                chain.request()
            }
            chain.proceed(request)
        }
        .apply {
            if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides @Singleton fun provideApi(retrofit: Retrofit): ApiService = retrofit.create(ApiService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun auth(impl: ApiAuthRepository): AuthRepository
    @Binds abstract fun staff(impl: StaffRepositoryImpl): StaffRepository
    @Binds abstract fun settings(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds abstract fun sync(impl: SyncRepositoryImpl): SyncRepository
    @Binds abstract fun menu(impl: MenuRepositoryImpl): MenuRepository
    @Binds abstract fun orders(impl: OrderRepositoryImpl): OrderRepository
    @Binds abstract fun bowls(impl: BowlRepositoryImpl): BowlRepository
    @Binds abstract fun exporter(impl: ReportExporterImpl): ReportExporter
}
