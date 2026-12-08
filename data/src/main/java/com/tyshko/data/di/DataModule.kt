package com.tyshko.data.di

import com.tyshko.data.BuildConfig
import com.tyshko.data.device.CalendarRepositoryImpl
import com.tyshko.data.device.ImageFileReader
import com.tyshko.data.device.LocationRepositoryImpl
import com.tyshko.data.local.datastore.SessionDataStore
import com.tyshko.data.local.datastore.TokenStore
import com.tyshko.data.local.db.AppDatabase
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.NetworkConfig
import com.tyshko.data.remote.NetworkJson
import com.tyshko.data.remote.api.AuthApi
import com.tyshko.data.remote.api.CommentApi
import com.tyshko.data.remote.api.EventApi
import com.tyshko.data.remote.api.FriendApi
import com.tyshko.data.remote.api.ReviewApi
import com.tyshko.data.remote.api.UserApi
import com.tyshko.data.remote.auth.AuthInterceptor
import com.tyshko.data.remote.auth.TokenAuthenticator
import com.tyshko.data.remote.auth.TokenRefreshApi
import com.tyshko.data.repository.AuthRepositoryImpl
import com.tyshko.data.repository.CommentRepositoryImpl
import com.tyshko.data.repository.EventRepositoryImpl
import com.tyshko.data.repository.FriendRepositoryImpl
import com.tyshko.data.repository.ReviewRepositoryImpl
import com.tyshko.data.repository.UserRepositoryImpl
import com.tyshko.domain.repository.AuthRepository
import com.tyshko.domain.repository.CalendarRepository
import com.tyshko.domain.repository.CommentRepository
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.FriendRepository
import com.tyshko.domain.repository.LocationRepository
import com.tyshko.domain.repository.ReviewRepository
import com.tyshko.domain.repository.UserRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

private val PLAIN_CLIENT = named("plainClient")
private val AUTHORIZED_CLIENT = named("authorizedClient")

val networkModule = module {
    single<Json> { NetworkJson.json }
    single { ImageUrlResolver(NetworkConfig.BASE_URL) }

    single {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
    }

    // Without the authenticator: used only for the token refresh call
    single(PLAIN_CLIENT) {
        OkHttpClient.Builder()
            .connectTimeout(NetworkConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NetworkConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    single<TokenRefreshApi> { buildRetrofit(get(PLAIN_CLIENT), get()).create(TokenRefreshApi::class.java) }

    single { AuthInterceptor(get()) }
    single { TokenAuthenticator(get(), get()) }

    single(AUTHORIZED_CLIENT) {
        OkHttpClient.Builder()
            .connectTimeout(NetworkConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NetworkConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(NetworkConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(get<AuthInterceptor>())
            .addInterceptor(get<HttpLoggingInterceptor>())
            .authenticator(get<TokenAuthenticator>())
            .build()
    }

    single { buildRetrofit(get(AUTHORIZED_CLIENT), get()) }

    single { get<Retrofit>().create(AuthApi::class.java) }
    single { get<Retrofit>().create(UserApi::class.java) }
    single { get<Retrofit>().create(EventApi::class.java) }
    single { get<Retrofit>().create(CommentApi::class.java) }
    single { get<Retrofit>().create(FriendApi::class.java) }
    single { get<Retrofit>().create(ReviewApi::class.java) }
}

val localModule = module {
    single { SessionDataStore(androidContext()) }
    single<TokenStore> { get<SessionDataStore>() }

    single { AppDatabase.create(androidContext()) }
    single { get<AppDatabase>().eventDao() }
    single { get<AppDatabase>().profileDao() }
}

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get(), get(), get()) }
    single<EventRepository> { EventRepositoryImpl(get(), get(), get(), get()) }
    single<CommentRepository> { CommentRepositoryImpl(get(), get()) }
    single<FriendRepository> { FriendRepositoryImpl(get(), get()) }
    single<ReviewRepository> { ReviewRepositoryImpl(get(), get()) }

    single<LocationRepository> { LocationRepositoryImpl(androidContext()) }
    single<CalendarRepository> { CalendarRepositoryImpl(androidContext()) }
    single { ImageFileReader(androidContext()) }
}

val dataModules = listOf(networkModule, localModule, repositoryModule)

private fun buildRetrofit(client: OkHttpClient, json: Json): Retrofit =
    Retrofit.Builder()
        .baseUrl(NetworkConfig.API_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
