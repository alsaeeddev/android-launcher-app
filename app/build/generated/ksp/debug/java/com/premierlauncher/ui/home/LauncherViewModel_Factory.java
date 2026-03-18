package com.premierlauncher.ui.home;

import com.premierlauncher.billing.BillingManager;
import com.premierlauncher.data.repository.AppRepository;
import com.premierlauncher.notifications.NotificationRepository;
import com.premierlauncher.utils.PreferencesManager;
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
public final class LauncherViewModel_Factory implements Factory<LauncherViewModel> {
  private final Provider<AppRepository> repositoryProvider;

  private final Provider<PreferencesManager> prefsProvider;

  private final Provider<NotificationRepository> notifRepoProvider;

  private final Provider<BillingManager> billingProvider;

  public LauncherViewModel_Factory(Provider<AppRepository> repositoryProvider,
      Provider<PreferencesManager> prefsProvider,
      Provider<NotificationRepository> notifRepoProvider,
      Provider<BillingManager> billingProvider) {
    this.repositoryProvider = repositoryProvider;
    this.prefsProvider = prefsProvider;
    this.notifRepoProvider = notifRepoProvider;
    this.billingProvider = billingProvider;
  }

  @Override
  public LauncherViewModel get() {
    return newInstance(repositoryProvider.get(), prefsProvider.get(), notifRepoProvider.get(), billingProvider.get());
  }

  public static LauncherViewModel_Factory create(Provider<AppRepository> repositoryProvider,
      Provider<PreferencesManager> prefsProvider,
      Provider<NotificationRepository> notifRepoProvider,
      Provider<BillingManager> billingProvider) {
    return new LauncherViewModel_Factory(repositoryProvider, prefsProvider, notifRepoProvider, billingProvider);
  }

  public static LauncherViewModel newInstance(AppRepository repository, PreferencesManager prefs,
      NotificationRepository notifRepo, BillingManager billing) {
    return new LauncherViewModel(repository, prefs, notifRepo, billing);
  }
}
