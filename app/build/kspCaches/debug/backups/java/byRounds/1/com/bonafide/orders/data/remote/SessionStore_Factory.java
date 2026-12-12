package com.bonafide.orders.data.remote;

import android.content.Context;
import com.google.gson.Gson;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class SessionStore_Factory implements Factory<SessionStore> {
  private final Provider<Context> contextProvider;

  private final Provider<Gson> gsonProvider;

  public SessionStore_Factory(Provider<Context> contextProvider, Provider<Gson> gsonProvider) {
    this.contextProvider = contextProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public SessionStore get() {
    return newInstance(contextProvider.get(), gsonProvider.get());
  }

  public static SessionStore_Factory create(Provider<Context> contextProvider,
      Provider<Gson> gsonProvider) {
    return new SessionStore_Factory(contextProvider, gsonProvider);
  }

  public static SessionStore newInstance(Context context, Gson gson) {
    return new SessionStore(context, gson);
  }
}
