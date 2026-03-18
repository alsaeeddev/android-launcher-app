package com.premierlauncher.di;

import com.premierlauncher.notifications.NotificationRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideNotificationRepositoryFactory implements Factory<NotificationRepository> {
  @Override
  public NotificationRepository get() {
    return provideNotificationRepository();
  }

  public static AppModule_ProvideNotificationRepositoryFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static NotificationRepository provideNotificationRepository() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideNotificationRepository());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideNotificationRepositoryFactory INSTANCE = new AppModule_ProvideNotificationRepositoryFactory();
  }
}
