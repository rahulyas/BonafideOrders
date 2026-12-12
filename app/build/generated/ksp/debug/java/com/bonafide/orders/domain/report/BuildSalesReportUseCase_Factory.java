package com.bonafide.orders.domain.report;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class BuildSalesReportUseCase_Factory implements Factory<BuildSalesReportUseCase> {
  @Override
  public BuildSalesReportUseCase get() {
    return newInstance();
  }

  public static BuildSalesReportUseCase_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static BuildSalesReportUseCase newInstance() {
    return new BuildSalesReportUseCase();
  }

  private static final class InstanceHolder {
    private static final BuildSalesReportUseCase_Factory INSTANCE = new BuildSalesReportUseCase_Factory();
  }
}
