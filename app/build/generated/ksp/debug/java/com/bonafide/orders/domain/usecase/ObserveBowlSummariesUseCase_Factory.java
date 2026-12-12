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
public final class ObserveBowlSummariesUseCase_Factory implements Factory<ObserveBowlSummariesUseCase> {
  private final Provider<BowlRepository> repoProvider;

  public ObserveBowlSummariesUseCase_Factory(Provider<BowlRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveBowlSummariesUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveBowlSummariesUseCase_Factory create(Provider<BowlRepository> repoProvider) {
    return new ObserveBowlSummariesUseCase_Factory(repoProvider);
  }

  public static ObserveBowlSummariesUseCase newInstance(BowlRepository repo) {
    return new ObserveBowlSummariesUseCase(repo);
  }
}
