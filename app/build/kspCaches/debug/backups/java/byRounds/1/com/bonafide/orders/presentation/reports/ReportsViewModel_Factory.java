package com.bonafide.orders.presentation.reports;

import com.bonafide.orders.domain.report.BuildSalesReportUseCase;
import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.ExportReportUseCase;
import com.bonafide.orders.domain.usecase.ObserveActiveBowlsUseCase;
import com.bonafide.orders.domain.usecase.ObserveMenuUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrdersBetweenUseCase;
import com.bonafide.orders.domain.usecase.ObserveReportEmailsUseCase;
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
public final class ReportsViewModel_Factory implements Factory<ReportsViewModel> {
  private final Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider;

  private final Provider<ObserveMenuUseCase> observeMenuProvider;

  private final Provider<ObserveActiveBowlsUseCase> observeBowlsProvider;

  private final Provider<ObserveReportEmailsUseCase> observeEmailsProvider;

  private final Provider<BuildSalesReportUseCase> buildReportProvider;

  private final Provider<ExportReportUseCase> exportReportProvider;

  private final Provider<AuthRepository> authProvider;

  public ReportsViewModel_Factory(
      Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider,
      Provider<ObserveMenuUseCase> observeMenuProvider,
      Provider<ObserveActiveBowlsUseCase> observeBowlsProvider,
      Provider<ObserveReportEmailsUseCase> observeEmailsProvider,
      Provider<BuildSalesReportUseCase> buildReportProvider,
      Provider<ExportReportUseCase> exportReportProvider, Provider<AuthRepository> authProvider) {
    this.observeOrdersBetweenProvider = observeOrdersBetweenProvider;
    this.observeMenuProvider = observeMenuProvider;
    this.observeBowlsProvider = observeBowlsProvider;
    this.observeEmailsProvider = observeEmailsProvider;
    this.buildReportProvider = buildReportProvider;
    this.exportReportProvider = exportReportProvider;
    this.authProvider = authProvider;
  }

  @Override
  public ReportsViewModel get() {
    return newInstance(observeOrdersBetweenProvider.get(), observeMenuProvider.get(), observeBowlsProvider.get(), observeEmailsProvider.get(), buildReportProvider.get(), exportReportProvider.get(), authProvider.get());
  }

  public static ReportsViewModel_Factory create(
      Provider<ObserveOrdersBetweenUseCase> observeOrdersBetweenProvider,
      Provider<ObserveMenuUseCase> observeMenuProvider,
      Provider<ObserveActiveBowlsUseCase> observeBowlsProvider,
      Provider<ObserveReportEmailsUseCase> observeEmailsProvider,
      Provider<BuildSalesReportUseCase> buildReportProvider,
      Provider<ExportReportUseCase> exportReportProvider, Provider<AuthRepository> authProvider) {
    return new ReportsViewModel_Factory(observeOrdersBetweenProvider, observeMenuProvider, observeBowlsProvider, observeEmailsProvider, buildReportProvider, exportReportProvider, authProvider);
  }

  public static ReportsViewModel newInstance(ObserveOrdersBetweenUseCase observeOrdersBetween,
      ObserveMenuUseCase observeMenu, ObserveActiveBowlsUseCase observeBowls,
      ObserveReportEmailsUseCase observeEmails, BuildSalesReportUseCase buildReport,
      ExportReportUseCase exportReport, AuthRepository auth) {
    return new ReportsViewModel(observeOrdersBetween, observeMenu, observeBowls, observeEmails, buildReport, exportReport, auth);
  }
}
