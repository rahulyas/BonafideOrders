package com.bonafide.orders.data.remote;

import com.bonafide.orders.data.local.BonafideDatabase;
import com.bonafide.orders.data.local.dao.BowlDao;
import com.bonafide.orders.data.local.dao.OrderDao;
import com.bonafide.orders.data.remote.api.ApiService;
import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.repository.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class SyncRepositoryImpl_Factory implements Factory<SyncRepositoryImpl> {
  private final Provider<ApiService> apiProvider;

  private final Provider<SessionStore> sessionProvider;

  private final Provider<AuthRepository> authProvider;

  private final Provider<SettingsRepository> settingsProvider;

  private final Provider<BonafideDatabase> databaseProvider;

  private final Provider<OrderDao> orderDaoProvider;

  private final Provider<BowlDao> bowlDaoProvider;

  public SyncRepositoryImpl_Factory(Provider<ApiService> apiProvider,
      Provider<SessionStore> sessionProvider, Provider<AuthRepository> authProvider,
      Provider<SettingsRepository> settingsProvider, Provider<BonafideDatabase> databaseProvider,
      Provider<OrderDao> orderDaoProvider, Provider<BowlDao> bowlDaoProvider) {
    this.apiProvider = apiProvider;
    this.sessionProvider = sessionProvider;
    this.authProvider = authProvider;
    this.settingsProvider = settingsProvider;
    this.databaseProvider = databaseProvider;
    this.orderDaoProvider = orderDaoProvider;
    this.bowlDaoProvider = bowlDaoProvider;
  }

  @Override
  public SyncRepositoryImpl get() {
    return newInstance(apiProvider.get(), sessionProvider.get(), authProvider.get(), settingsProvider.get(), databaseProvider.get(), orderDaoProvider.get(), bowlDaoProvider.get());
  }

  public static SyncRepositoryImpl_Factory create(Provider<ApiService> apiProvider,
      Provider<SessionStore> sessionProvider, Provider<AuthRepository> authProvider,
      Provider<SettingsRepository> settingsProvider, Provider<BonafideDatabase> databaseProvider,
      Provider<OrderDao> orderDaoProvider, Provider<BowlDao> bowlDaoProvider) {
    return new SyncRepositoryImpl_Factory(apiProvider, sessionProvider, authProvider, settingsProvider, databaseProvider, orderDaoProvider, bowlDaoProvider);
  }

  public static SyncRepositoryImpl newInstance(ApiService api, SessionStore session,
      AuthRepository auth, SettingsRepository settings, BonafideDatabase database,
      OrderDao orderDao, BowlDao bowlDao) {
    return new SyncRepositoryImpl(api, session, auth, settings, database, orderDao, bowlDao);
  }
}
