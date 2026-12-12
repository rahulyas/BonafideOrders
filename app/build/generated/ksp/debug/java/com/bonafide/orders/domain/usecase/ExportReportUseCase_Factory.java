package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.ReportExporter;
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
public final class ExportReportUseCase_Factory implements Factory<ExportReportUseCase> {
  private final Provider<ReportExporter> exporterProvider;

  public ExportReportUseCase_Factory(Provider<ReportExporter> exporterProvider) {
    this.exporterProvider = exporterProvider;
  }

  @Override
  public ExportReportUseCase get() {
    return newInstance(exporterProvider.get());
  }

  public static ExportReportUseCase_Factory create(Provider<ReportExporter> exporterProvider) {
    return new ExportReportUseCase_Factory(exporterProvider);
  }

  public static ExportReportUseCase newInstance(ReportExporter exporter) {
    return new ExportReportUseCase(exporter);
  }
}
