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
public final class ExportOrderSlipUseCase_Factory implements Factory<ExportOrderSlipUseCase> {
  private final Provider<ReportExporter> exporterProvider;

  public ExportOrderSlipUseCase_Factory(Provider<ReportExporter> exporterProvider) {
    this.exporterProvider = exporterProvider;
  }

  @Override
  public ExportOrderSlipUseCase get() {
    return newInstance(exporterProvider.get());
  }

  public static ExportOrderSlipUseCase_Factory create(Provider<ReportExporter> exporterProvider) {
    return new ExportOrderSlipUseCase_Factory(exporterProvider);
  }

  public static ExportOrderSlipUseCase newInstance(ReportExporter exporter) {
    return new ExportOrderSlipUseCase(exporter);
  }
}
