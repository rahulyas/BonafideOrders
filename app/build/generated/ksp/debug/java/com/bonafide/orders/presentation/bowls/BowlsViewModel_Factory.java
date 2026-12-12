package com.bonafide.orders.presentation.bowls;

import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.ObserveBowlSummariesUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrdersBetweenUseCase;
import com.bonafide.orders.domain.usecase.StartBowlBatchUseCase;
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
public final class BowlsViewModel_Factory implements Factory<BowlsViewModel> {
  private final Provider<ObserveBowlSummariesUseCase> observeSummariesProvider;

  private final Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider;

  private final Provider<StartBowlBatchUseCase> startBatchProvider;

  private final Provider<AuthRepository> authProvider;

  public BowlsViewModel_Factory(Provider<ObserveBowlSummariesUseCase> observeSummariesProvider,
      Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider,
      Provider<StartBowlBatchUseCase> startBatchProvider, Provider<AuthRepository> authProvider) {
    this.observeSummariesProvider = observeSummariesProvider;
    this.observeOrdersBetweenProvider = observeOrdersBetweenProvider;
    this.startBatchProvider = startBatchProvider;
    this.authProvider = authProvider;
  }

  @Override
  public BowlsViewModel get() {
    return newInstance(observeSummariesProvider.get(), observeOrdersBetweenProvider.get(), startBatchProvider.get(), authProvider.get());
  }

  public static BowlsViewModel_Factory create(
      Provider<ObserveBowlSummariesUseCase> observeSummariesProvider,
      Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider,
      Provider<StartBowlBatchUseCase> startBatchProvider, Provider<AuthRepository> authProvider) {
    return new BowlsViewModel_Factory(observeSummariesProvider, observeOrdersBetweenProvider, startBatchProvider, authProvider);
  }

  public static BowlsViewModel newInstance(ObserveBowlSummariesUseCase observeSummaries,
      ObserveOrdersBetweenUseCase observeOrdersBetween, StartBowlBatchUseCase startBatch,
      AuthRepository auth) {
    return new BowlsViewModel(observeSummaries, observeOrdersBetween, startBatch, auth);
  }
}
