package com.premierlauncher.utils;

import android.content.Context;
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
    "cast"
})
public final class PackageUtils_Factory implements Factory<PackageUtils> {
  private final Provider<Context> contextProvider;

  public PackageUtils_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PackageUtils get() {
    return newInstance(contextProvider.get());
  }

  public static PackageUtils_Factory create(Provider<Context> contextProvider) {
    return new PackageUtils_Factory(contextProvider);
  }

  public static PackageUtils newInstance(Context context) {
    return new PackageUtils(context);
  }
}
