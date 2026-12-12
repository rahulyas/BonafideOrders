package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.BowlRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class StartBowlBatchUseCase_Factory implements Factory<StartBowlBatchUseCase> {
  private final Provider<BowlRepository> repoProvider;

  public StartBowlBatchUseCase_Factory(Provider<BowlRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public StartBowlBatchUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static StartBowlBatchUseCase_Factory create(Provider<BowlRepository> repoProvider) {
    return new StartBowlBatchUseCase_Factory(repoProvider);
  }

  public static StartBowlBatchUseCase newInstance(BowlRepository repo) {
    return new StartBowlBatchUseCase(repo);
  }
}
