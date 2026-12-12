package com.bonafide.orders.data.repository;

import com.bonafide.orders.data.local.dao.MenuDao;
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
public final class MenuRepositoryImpl_Factory implements Factory<MenuRepositoryImpl> {
  private final Provider<MenuDao> daoProvider;

  public MenuRepositoryImpl_Factory(Provider<MenuDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public MenuRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static MenuRepositoryImpl_Factory create(Provider<MenuDao> daoProvider) {
    return new MenuRepositoryImpl_Factory(daoProvider);
  }

  public static MenuRepositoryImpl newInstance(MenuDao dao) {
    return new MenuRepositoryImpl(dao);
  }
}
