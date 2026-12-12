package com.bonafide.orders.di;

import com.bonafide.orders.data.local.BonafideDatabase;
import com.bonafide.orders.data.local.dao.BowlDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class DatabaseModule_ProvideBowlDaoFactory implements Factory<BowlDao> {
  private final Provider<BonafideDatabase> dbProvider;

  public DatabaseModule_ProvideBowlDaoFactory(Provider<BonafideDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public BowlDao get() {
    return provideBowlDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideBowlDaoFactory create(Provider<BonafideDatabase> dbProvider) {
    return new DatabaseModule_ProvideBowlDaoFactory(dbProvider);
  }

  public static BowlDao provideBowlDao(BonafideDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideBowlDao(db));
  }
}
