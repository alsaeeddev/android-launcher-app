package com.premierlauncher.notifications;

import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LauncherNotificationListener_MembersInjector implements MembersInjector<LauncherNotificationListener> {
  private final Provider<NotificationRepository> notificationRepositoryProvider;

  public LauncherNotificationListener_MembersInjector(
      Provider<NotificationRepository> notificationRepositoryProvider) {
    this.notificationRepositoryProvider = notificationRepositoryProvider;
  }

  public static MembersInjector<LauncherNotificationListener> create(
      Provider<NotificationRepository> notificationRepositoryProvider) {
    return new LauncherNotificationListener_MembersInjector(notificationRepositoryProvider);
  }

  @Override
  public void injectMembers(LauncherNotificationListener instance) {
    injectNotificationRepository(instance, notificationRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.premierlauncher.notifications.LauncherNotificationListener.notificationRepository")
  public static void injectNotificationRepository(LauncherNotificationListener instance,
      NotificationRepository notificationRepository) {
    instance.notificationRepository = notificationRepository;
  }
}
