package com.premierlauncher.billing;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "cast"
})
public final class BillingManager_Factory implements Factory<BillingManager> {
  @Override
  public BillingManager get() {
    return newInstance();
  }

  public static BillingManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static BillingManager newInstance() {
    return new BillingManager();
  }

  private static final class InstanceHolder {
    private static final BillingManager_Factory INSTANCE = new BillingManager_Factory();
  }
}
