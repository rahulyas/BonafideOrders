package com.bonafide.orders.di;

import com.bonafide.orders.data.remote.SessionStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class NetworkModule_ProvideOkHttpFactory implements Factory<OkHttpClient> {
  private final Provider<SessionStore> sessionProvider;

  public NetworkModule_ProvideOkHttpFactory(Provider<SessionStore> sessionProvider) {
    this.sessionProvider = sessionProvider;
  }

  @Override
  public OkHttpClient get() {
    return provideOkHttp(sessionProvider.get());
  }

  public static NetworkModule_ProvideOkHttpFactory create(Provider<SessionStore> sessionProvider) {
    return new NetworkModule_ProvideOkHttpFactory(sessionProvider);
  }

  public static OkHttpClient provideOkHttp(SessionStore session) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideOkHttp(session));
  }
}
